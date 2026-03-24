package com.smartgrocery.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Request to add an item to shopping cart")
public class CartItemRequest {
    @NotNull
    @Schema(description = "ID of the product to add", example = "1")
    private Long productId;

    @NotNull
    @Min(1)
    @Schema(description = "Quantity of the product", example = "2", minimum = "1")
    private Integer quantity;
}
