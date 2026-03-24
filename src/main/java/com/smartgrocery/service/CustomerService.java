package com.smartgrocery.service;

import com.smartgrocery.dto.request.CartItemRequest;
import com.smartgrocery.dto.request.OrderRequest;
import com.smartgrocery.dto.request.PaymentRequest;
import com.smartgrocery.entity.*;
import com.smartgrocery.enums.OrderStatus;
import com.smartgrocery.enums.PaymentStatus;
import com.smartgrocery.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public Cart getOrCreateCart(User customer) {
        return cartRepository.findByCustomerId(customer.getId())
                .orElseGet(() -> {
                    Cart cart = Cart.builder().customer(customer).build();
                    return cartRepository.save(cart);
                });
    }

    @Transactional
    public Cart addToCart(User customer, CartItemRequest request) {
        Cart cart = getOrCreateCart(customer);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive() || product.getCurrentStock() < request.getQuantity()) {
            throw new RuntimeException("Product not available in requested quantity");
        }

        // Enforce min/max purchase limits
        int minQty = product.getMinQuantity() != null ? product.getMinQuantity() : 1;
        int maxQty = product.getMaxQuantity() != null
                ? Math.min(product.getMaxQuantity(), product.getCurrentStock())
                : product.getCurrentStock();

        if (request.getQuantity() < minQty) {
            throw new RuntimeException("Minimum purchase quantity is " + minQty);
        }
        if (request.getQuantity() > maxQty) {
            throw new RuntimeException("Maximum purchase quantity is " + maxQty);
        }

        cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .ifPresentOrElse(
                        existing -> {
                            int newTotal = existing.getQuantity() + request.getQuantity();
                            if (newTotal > maxQty) {
                                newTotal = maxQty; // cap at max limit
                            }
                            existing.setQuantity(newTotal);
                            cartItemRepository.save(existing);
                        },
                        () -> {
                            CartItem item = CartItem.builder()
                                    .cart(cart)
                                    .product(product)
                                    .quantity(request.getQuantity())
                                    .build();
                            cartItemRepository.save(item);
                        });

        return cartRepository.findById(cart.getId()).orElse(cart);
    }

    @Transactional
    public void removeCartItem(Long cartItemId, User customer) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        if (!item.getCart().getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        cartItemRepository.delete(item);
    }

    @Transactional
    public void updateCartItemQuantity(Long cartItemId, int newQuantity, User customer) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (newQuantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        Product product = item.getProduct();
        int minQty = product.getMinQuantity() != null ? product.getMinQuantity() : 1;
        int maxQty = product.getMaxQuantity() != null
                ? Math.min(product.getMaxQuantity(), product.getCurrentStock())
                : product.getCurrentStock();

        if (newQuantity < minQty) {
            throw new RuntimeException("Minimum purchase quantity is " + minQty);
        }
        if (newQuantity > maxQty) {
            throw new RuntimeException("Maximum purchase quantity is " + maxQty + ". Available stock: " + product.getCurrentStock());
        }
        if (!product.isActive()) {
            throw new RuntimeException("Product is no longer available");
        }

        item.setQuantity(newQuantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public Order placeOrder(User customer, OrderRequest request) {
        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;
        Order order = Order.builder()
                .customer(customer)
                .deliveryName(request.getDeliveryName())
                .deliveryPhone(request.getDeliveryPhone())
                .deliveryAddress(request.getDeliveryAddress())
                .status(OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)
                .build();
        order = orderRepository.save(order);

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (product.getCurrentStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();
            order.getItems().add(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total);
        orderRepository.save(order);

        // Create pending payment
        Payment payment = Payment.builder()
                .order(order)
                .amount(total)
                .status(PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        // Cart is NOT cleared here — only cleared after payment

        return order;
    }

    @Transactional
    public Payment makePayment(Long orderId, User customer, PaymentRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment record not found"));

        payment.setMethod(request.getMethod());
        payment.setTransactionId(request.getTransactionId());
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());

        // Reduce stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setCurrentStock(product.getCurrentStock() - item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        // Clear cart after payment (safety net)
        cartRepository.findByCustomerId(customer.getId()).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });

        return paymentRepository.save(payment);
    }

    public List<Order> getOrderHistory(Long customerId) {
        return orderRepository.findByCustomerIdOrderByPlacedAtDesc(customerId);
    }

    public Order getOrderForInvoice(Long orderId, Long customerId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new RuntimeException("Unauthorized");
        }
        return order;
    }

    public java.util.Optional<Payment> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
}
