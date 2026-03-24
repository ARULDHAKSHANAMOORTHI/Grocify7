package com.smartgrocery.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "Request to place a new order")
public class OrderRequest {
    @NotBlank
    @Schema(description = "Recipient's name", example = "John Smith")
    private String deliveryName;

    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be exactly 10 digits")
    @Schema(description = "Recipient's phone number (10 digits only)", example = "9876543210")
    private String deliveryPhone;

    @NotBlank
    @Schema(description = "Delivery address", example = "123 Main Street, Apt 4B, New York, NY 10001")
    private String deliveryAddress;
}
