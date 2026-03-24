package com.smartgrocery.service;

import com.smartgrocery.dto.request.PublishProductRequest;
import com.smartgrocery.dto.response.DashboardResponse;
import com.smartgrocery.entity.*;
import com.smartgrocery.enums.*;
import com.smartgrocery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

        private final SupplierProductRepository supplierProductRepository;
        private final ProductRepository productRepository;
        private final OrderRepository orderRepository;
        private final UserRepository userRepository;
        private final SupplierPaymentRepository supplierPaymentRepository;
        private final MessageRepository messageRepository;
        private final DeliveryRepository deliveryRepository;
        private final WarehouseStockRepository warehouseStockRepository;

        public DashboardResponse getDashboard(Long adminId) {
                return DashboardResponse.builder()
                                .totalProducts(productRepository.count())
                                .totalOrders(orderRepository.count())
                                .pendingSupplierRequests(supplierProductRepository
                                                .findByStatus(SupplierProductStatus.PENDING).size())
                                .pendingPayments(supplierPaymentRepository.findAll().stream()
                                                .filter(p -> p.getStatus() == PaymentStatus.PENDING).count())
                                .lowStockProducts(productRepository.findLowStockProducts(10).size())
                                .freeDeliveryAgents(userRepository.findByRole(Role.DELIVERY_AGENT).stream()
                                                .filter(User::isActive).count())
                                .unreadMessages(messageRepository.countByReceiverIdAndReadFalse(adminId))
                                .build();
        }

        public List<SupplierProduct> getPendingSupplierProducts() {
                return supplierProductRepository.findByStatus(SupplierProductStatus.PENDING);
        }

        /**
         * RECEIVED or PAID supplier products with remaining unpublished stock can be
         * published.
         * Products only disappear from this list when all stock has been published.
         */
        public List<SupplierProduct> getPublishableSupplierProducts() {
                List<SupplierProduct> publishable = new java.util.ArrayList<>();
                publishable.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.RECEIVED));
                publishable.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.PAID));
                return publishable.stream()
                                .filter(sp -> {
                                        int published = sp.getPublishedQuantity() != null ? sp.getPublishedQuantity()
                                                        : 0;
                                        return sp.getQuantity() - published > 0;
                                })
                                .collect(java.util.stream.Collectors.toList());
        }

        public List<SupplierProduct> getAllSupplierProducts() {
                // Show PENDING (approval), RECEIVED (payment), APPROVED, and PAID (history +
                // invoice)
                List<SupplierProduct> all = new java.util.ArrayList<>();
                all.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.PENDING));
                all.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.APPROVED));
                all.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.RECEIVED));
                all.addAll(supplierProductRepository.findByStatus(SupplierProductStatus.PAID));
                return all;
        }

        @Transactional
        public SupplierProduct approveSupplierProduct(Long id, String remarks) {
                SupplierProduct product = supplierProductRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Supplier product not found"));
                product.setStatus(SupplierProductStatus.APPROVED);
                product.setAdminRemarks(remarks);
                return supplierProductRepository.save(product);
        }

        @Transactional
        public SupplierProduct rejectSupplierProduct(Long id, String remarks) {
                SupplierProduct product = supplierProductRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Supplier product not found"));
                product.setStatus(SupplierProductStatus.REJECTED);
                product.setAdminRemarks(remarks);
                return supplierProductRepository.save(product);
        }

        @Transactional
        public SupplierPayment paySupplier(Long supplierProductId, String paymentMethod, String transactionId) {
                SupplierProduct supplierProduct = supplierProductRepository.findById(supplierProductId)
                                .orElseThrow(() -> new RuntimeException("Supplier product not found"));

                if (supplierProduct.getStatus() != SupplierProductStatus.RECEIVED) {
                        throw new RuntimeException("Product not yet received by inventory");
                }

                SupplierPayment payment = SupplierPayment.builder()
                                .supplierProduct(supplierProduct)
                                .supplier(supplierProduct.getSupplier())
                                .amount(supplierProduct.getPricePerUnit()
                                                .multiply(java.math.BigDecimal.valueOf(supplierProduct.getQuantity())))
                                .status(PaymentStatus.COMPLETED)
                                .paidAt(LocalDateTime.now())
                                .paymentMethod(paymentMethod)
                                .transactionId(transactionId)
                                .build();

                supplierProduct.setStatus(SupplierProductStatus.PAID);
                supplierProductRepository.save(supplierProduct);

                return supplierPaymentRepository.save(payment);
        }

        public SupplierPayment getSupplierPayment(Long id) {
                return supplierPaymentRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Payment record not found"));
        }

        public SupplierPayment getSupplierPaymentByProductId(Long supplierProductId) {
                return supplierPaymentRepository.findBySupplierProductId(supplierProductId)
                                .orElseThrow(() -> new RuntimeException("Payment record not found for this product"));
        }

        @Transactional
        public Product publishProduct(PublishProductRequest request) {
                SupplierProduct supplierProduct = supplierProductRepository.findById(request.getSupplierProductId())
                                .orElseThrow(() -> new RuntimeException("Supplier product not found"));

                // Block publishing if inventory has not received the goods yet
                if (supplierProduct.getStatus() != SupplierProductStatus.RECEIVED
                                && supplierProduct.getStatus() != SupplierProductStatus.PAID) {
                        throw new RuntimeException(
                                        "Cannot publish: product has not been received from the supplier yet. Current status: "
                                                        + supplierProduct.getStatus());
                }

                // Calculate remaining supplier stock
                int alreadyPublished = supplierProduct.getPublishedQuantity() != null
                                ? supplierProduct.getPublishedQuantity()
                                : 0;
                int remainingSupplierStock = supplierProduct.getQuantity() - alreadyPublished;

                if (remainingSupplierStock <= 0) {
                        throw new RuntimeException("No remaining supplier stock to publish. All "
                                        + supplierProduct.getQuantity() + " units already published.");
                }

                // Determine how many units to publish
                int quantityToPublish = (request.getInitialStock() != null && request.getInitialStock() > 0)
                                ? request.getInitialStock()
                                : remainingSupplierStock;

                if (quantityToPublish > remainingSupplierStock) {
                        throw new RuntimeException("Cannot publish " + quantityToPublish + " units. Only "
                                        + remainingSupplierStock + " remaining from supplier stock.");
                }

                // 1. Match by supplier product ID (exact match from inventory receipt)
                Product product = productRepository.findAll().stream()
                                .filter(p -> p.getSupplierProduct() != null &&
                                                p.getSupplierProduct().getId().equals(supplierProduct.getId()))
                                .findFirst()
                                // 2. Fallback: match by product name (handles re-stock of same product)
                                .orElseGet(() -> productRepository.findAll().stream()
                                                .filter(p -> p.getName() != null
                                                                && p.getName().equalsIgnoreCase(request.getName()))
                                                .findFirst()
                                                .orElse(Product.builder()
                                                                .supplierProduct(supplierProduct)
                                                                .currentStock(0)
                                                                .build()));

                product.setName(request.getName());
                product.setDescription(request.getDescription());
                product.setPictureUrl(supplierProduct.getPictureUrl());
                product.setPrice(request.getPrice());
                product.setMinQuantity(request.getMinQuantity());
                product.setMaxQuantity(request.getMaxQuantity());
                product.setCategory(request.getCategory() != null ? request.getCategory()
                                : com.smartgrocery.enums.ProductCategory.OTHER);
                product.setActive(true); // publish to shop

                // Add only the specified quantity to customer stock
                product.setCurrentStock(product.getCurrentStock() + quantityToPublish);
                product.setSupplierProduct(supplierProduct);

                // Track how much has been published from this supplier product
                supplierProduct.setPublishedQuantity(alreadyPublished + quantityToPublish);
                supplierProductRepository.save(supplierProduct);

                return productRepository.save(product);
        }

        @Transactional
        public Order assignDeliveryAgent(Long orderId, Long agentId) {
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new RuntimeException("Order not found"));
                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new RuntimeException("Agent not found"));

                order.setDeliveryAgent(agent);
                order.setStatus(OrderStatus.LOADING);

                Delivery delivery = Delivery.builder()
                                .order(order)
                                .deliveryAgent(agent)
                                .status(DeliveryStatus.ASSIGNED)
                                .build();

                deliveryRepository.save(delivery);
                return orderRepository.save(order);
        }

        public List<User> getFreeDeliveryAgents() {
                return userRepository.findByRoleAndActive(Role.DELIVERY_AGENT, true);
        }

        public List<Order> getAllOrders() {
                return orderRepository.findAllByOrderByPlacedAtDesc();
        }

        public List<com.smartgrocery.entity.Product> getAllPublishedProducts() {
                return productRepository.findAll();
        }

        @Transactional
        public com.smartgrocery.entity.Product updateProductCategory(Long id,
                        com.smartgrocery.enums.ProductCategory category) {
                com.smartgrocery.entity.Product product = productRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Product not found"));
                product.setCategory(category);
                return productRepository.save(product);
        }
}
