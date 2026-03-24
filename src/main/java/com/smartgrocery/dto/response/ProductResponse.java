package com.smartgrocery.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "Product information response")
public class ProductResponse {
    @Schema(description = "Unique product ID", example = "1")
    private Long id;
    
    @Schema(description = "Product name", example = "Organic Apples")
    private String name;
    
    @Schema(description = "Product description", example = "Fresh organic apples")
    private String description;
    
    @Schema(description = "Product image URL", example = "https://example.com/images/apples.jpg")
    private String pictureUrl;
    
    @Schema(description = "Product price", example = "5.99")
    private BigDecimal price;
    
    @Schema(description = "Current stock quantity", example = "50")
    private Integer currentStock;
    
    @Schema(description = "Minimum order quantity", example = "1")
    private Integer minQuantity;
    
    @Schema(description = "Maximum order quantity", example = "100")
    private Integer maxQuantity;
    
    @Schema(description = "Is product active for sale", example = "true")
    private boolean active;
}
