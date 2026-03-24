package com.smartgrocery.dto.request;

import com.smartgrocery.enums.TransportMode;
import com.smartgrocery.enums.VehicleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "Request to submit a product for supplier")
public class SupplierProductRequest {
    @NotBlank
    @Schema(description = "Product name", example = "Organic Apples")
    private String name;

    @Schema(description = "Product description", example = "Fresh organic apples from local farm")
    private String description;

    @NotNull
    @Min(1)
    @Schema(description = "Quantity available", example = "100", minimum = "1")
    private Integer quantity;

    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Product expiry date", example = "2024-12-31")
    private LocalDate expiryDate;

    @NotNull
    @Schema(description = "Transport mode", example = "COMPANY")
    private TransportMode transportMode;

    @Schema(description = "Vehicle type (for COMPANY transport)", example = "REFRIGERATED")
    private VehicleType vehicleType;

    @NotBlank
    @Schema(description = "Warehouse/storage location", example = "New York Warehouse A")
    private String location;

    @NotNull
    @DecimalMin("0.01")
    @Schema(description = "Price per unit", example = "5.99", minimum = "0.01")
    private BigDecimal pricePerUnit;

    @Schema(description = "Vehicle number (required for SELF transport)", example = "KA-01-AB-1234")
    private String vehicleNumber;
}
