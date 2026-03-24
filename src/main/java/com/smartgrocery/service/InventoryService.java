package com.smartgrocery.service;

import com.smartgrocery.dto.response.StockAlertResponse;
import com.smartgrocery.entity.*;
import com.smartgrocery.enums.*;
import com.smartgrocery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final SupplierProductRepository supplierProductRepository;
    private final WarehouseStockRepository warehouseStockRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final MessageService messageService;
    private final DeliveryRepository deliveryRepository;

    @Transactional
    public SupplierProduct confirmReceipt(Long supplierProductId, String warehouseLocation) {
        SupplierProduct supplierProduct = supplierProductRepository.findById(supplierProductId)
                .orElseThrow(() -> new RuntimeException("Supplier product not found"));

        supplierProduct.setStatus(SupplierProductStatus.RECEIVED);
        supplierProductRepository.save(supplierProduct);

        // Find existing product: match by supplier product ID, then by name (prevent
        // duplicates on restock)
        Product product = productRepository.findAll().stream()
                .filter(p -> p.getSupplierProduct() != null &&
                        p.getSupplierProduct().getId().equals(supplierProductId))
                .findFirst()
                .orElseGet(() -> productRepository.findAll().stream()
                        .filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(supplierProduct.getName()))
                        .findFirst()
                        .orElseGet(() -> {
                            // Auto-create inactive product so stock is always tracked
                            Product newProduct = Product.builder()
                                    .supplierProduct(supplierProduct)
                                    .name(supplierProduct.getName())
                                    .description(supplierProduct.getDescription())
                                    .pictureUrl(supplierProduct.getPictureUrl())
                                    .price(supplierProduct.getPricePerUnit())
                                    .currentStock(0)
                                    .active(false) // not published to shop yet — admin publishes later
                                    .build();
                            return productRepository.save(newProduct);
                        }));

        // Save warehouse stock entry
        WarehouseStock stock = WarehouseStock.builder()
                .product(product)
                .quantity(supplierProduct.getQuantity())
                .warehouseLocation(warehouseLocation)
                .receivedDate(LocalDate.now())
                .expiryDate(supplierProduct.getExpiryDate())
                .build();
        warehouseStockRepository.save(stock);

        // Do NOT add to product.currentStock here — stock is added when admin publishes
        // This prevents double-counting (once at receipt + once at publish)

        // Send notification to Admin that goods have been received
        User admin = userRepository.findByRole(Role.ADMIN).stream().findFirst().orElse(null);
        if (admin != null) {
            // Find any user with INVENTORY_MANAGER role to send message
            User sender = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.INVENTORY_MANAGER)
                    .findFirst()
                    .orElse(admin); // fallback to admin as sender if no inventory manager

            String messageBody = String.format(
                    "✅ Goods Received: %s\n" +
                            "Supplier: %s\n" +
                            "Quantity: %d units\n" +
                            "Warehouse Location: %s\n" +
                            "Expiry Date: %s\n" +
                            "\nReady for payment processing.",
                    supplierProduct.getName(),
                    supplierProduct.getSupplier().getName(),
                    supplierProduct.getQuantity(),
                    warehouseLocation,
                    supplierProduct.getExpiryDate());

            try {
                Message notification = Message.builder()
                        .sender(sender)
                        .receiver(admin)
                        .subject("Goods Received: " + supplierProduct.getName())
                        .body(messageBody)
                        .refType("SUPPLIER_PRODUCT")
                        .refId(supplierProduct.getId())
                        .read(false)
                        .sentAt(LocalDateTime.now())
                        .build();
                messageRepository.save(notification);
            } catch (Exception e) {
                // Log but don't fail - message sending is not critical
                System.err.println("Failed to send notification: " + e.getMessage());
            }
        }

        return supplierProduct;
    }

    @Transactional
    public Order markOrderLoaded(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        // Reduce warehouse stock for each order item
        for (var item : order.getItems()) {
            List<WarehouseStock> stocks = warehouseStockRepository.findByProductId(item.getProduct().getId());
            int remaining = item.getQuantity();
            for (WarehouseStock ws : stocks) {
                if (remaining <= 0)
                    break;
                if (ws.getQuantity() <= 0)
                    continue;

                int deduct = Math.min(ws.getQuantity(), remaining);
                ws.setQuantity(ws.getQuantity() - deduct);
                warehouseStockRepository.save(ws);
                remaining -= deduct;
            }
        }

        // Also update delivery status to LOADED so delivery agent knows it's ready
        deliveryRepository.findByOrderId(orderId).ifPresent(delivery -> {
            delivery.setStatus(DeliveryStatus.LOADED);
            deliveryRepository.save(delivery);
        });

        return orderRepository.save(order);
    }

    public List<Order> getOrdersToLoad() {
        return orderRepository.findByStatus(OrderStatus.LOADING);
    }

    public List<WarehouseStock> getAllStock() {
        return warehouseStockRepository.findAll();
    }

    public List<StockAlertResponse> getExpiringStock() {
        LocalDate thirtyDaysLater = LocalDate.now().plusDays(30);
        return warehouseStockRepository.findExpiringSoon(thirtyDaysLater).stream()
                .map(ws -> StockAlertResponse.builder()
                        .productId(ws.getProduct().getId())
                        .productName(ws.getProduct().getName())
                        .currentStock(ws.getQuantity())
                        .expiryDate(ws.getExpiryDate())
                        .alertType("EXPIRING_SOON")
                        .warehouseLocation(ws.getWarehouseLocation())
                        .build())
                .collect(Collectors.toList());
    }

    public List<StockAlertResponse> getCriticalStock() {
        return productRepository.findLowStockProducts(10).stream()
                .map(p -> StockAlertResponse.builder()
                        .productId(p.getId())
                        .productName(p.getName())
                        .currentStock(p.getCurrentStock())
                        .alertType("LOW_STOCK")
                        .build())
                .collect(Collectors.toList());
    }

    public List<Message> getMessages(Long userId) {
        return messageRepository.findByReceiverIdOrderBySentAtDesc(userId);
    }

    public List<SupplierProduct> getApprovedSupplierProducts() {
        return supplierProductRepository.findByStatus(SupplierProductStatus.APPROVED);
    }
}
