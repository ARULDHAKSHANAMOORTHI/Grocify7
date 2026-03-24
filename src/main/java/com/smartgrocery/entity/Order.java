package com.smartgrocery.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.smartgrocery.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User customer;

    @Column(name = "delivery_name", length = 100)
    private String deliveryName;

    @Column(name = "delivery_phone", length = 20)
    private String deliveryPhone;

    @Column(name = "delivery_address", nullable = false, columnDefinition = "TEXT")
    private String deliveryAddress;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.PLACED;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "delivery_agent_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User deliveryAgent;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnoreProperties("order")
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @Column(name = "placed_at")
    private LocalDateTime placedAt;

    @PrePersist
    protected void onCreate() {
        placedAt = LocalDateTime.now();
    }
}
