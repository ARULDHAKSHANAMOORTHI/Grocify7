package com.smartgrocery.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.smartgrocery.enums.SupplierProductStatus;
import com.smartgrocery.enums.TransportMode;
import com.smartgrocery.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supplier_id", nullable = false)
    @JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "password" })
    private User supplier;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "picture_url", length = 500)
    private String pictureUrl;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_mode", nullable = false, columnDefinition = "VARCHAR(50)")
    private TransportMode transportMode;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", columnDefinition = "VARCHAR(50)")
    private VehicleType vehicleType;

    @Column(nullable = false)
    private String location;

    @Column(name = "price_per_unit", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerUnit;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SupplierProductStatus status = SupplierProductStatus.PENDING;

    @Column(name = "admin_remarks", length = 500)
    private String adminRemarks;

    @Column(name = "vehicle_number", length = 50)
    private String vehicleNumber;

    @Column(name = "published_quantity")
    @Builder.Default
    private Integer publishedQuantity = 0;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onCreate() {
        submittedAt = LocalDateTime.now();
    }
}
