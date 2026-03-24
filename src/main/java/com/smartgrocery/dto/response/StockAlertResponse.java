package com.smartgrocery.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;

@Data
@Builder
public class StockAlertResponse {
    private Long productId;
    private String productName;
    private Integer currentStock;
    private LocalDate expiryDate;
    private String alertType;  // "LOW_STOCK" or "EXPIRING_SOON"
    private String warehouseLocation;
}
