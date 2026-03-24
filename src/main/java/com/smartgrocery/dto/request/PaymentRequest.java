package com.smartgrocery.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request to process payment for an order")
public class PaymentRequest {
    @NotBlank
    @Schema(description = "Payment method", example = "CREDIT_CARD", allowableValues = {"CREDIT_CARD", "DEBIT_CARD", "NET_BANKING", "UPI"})
    private String method;

    @Schema(description = "Transaction ID from payment gateway (optional)", example = "TXN123456789")
    private String transactionId;
}
