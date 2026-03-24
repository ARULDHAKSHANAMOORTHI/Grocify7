package com.smartgrocery.dto.request;

import com.smartgrocery.enums.ProductCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PublishProductRequest {
    @NotNull
    private Long supplierProductId;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @Min(1)
    private Integer minQuantity = 1;

    private Integer maxQuantity;

    @NotNull(message = "Stock quantity must not be null")
    @Min(value = 1, message = "Stock quantity must be at least 1")
    private Integer initialStock;

    private ProductCategory category = ProductCategory.OTHER;
}
