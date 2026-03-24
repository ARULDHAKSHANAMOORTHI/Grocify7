package com.smartgrocery.dto.response;

import com.smartgrocery.enums.OrderStatus;
import com.smartgrocery.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Complete order information")
public class OrderResponse {
    @Schema(description = "Unique order ID", example = "1")
    private Long id;
    
    @Schema(description = "Customer name", example = "John Doe")
    private String customerName;
    
    @Schema(description = "Recipient name", example = "Jane Doe")
    private String deliveryName;
    
    @Schema(description = "Recipient phone", example = "+1234567890")
    private String deliveryPhone;
    
    @Schema(description = "Delivery address", example = "123 Main St, New York, NY 10001")
    private String deliveryAddress;
    
    @Schema(description = "Total order amount", example = "99.99")
    private BigDecimal totalAmount;
    
    @Schema(description = "Order status", example = "PENDING")
    private OrderStatus status;
    
    @Schema(description = "Payment status", example = "PENDING")
    private PaymentStatus paymentStatus;
    
    @Schema(description = "Assigned delivery agent name", example = "Mike Johnson")
    private String deliveryAgentName;
    
    @Schema(description = "Order placement timestamp", example = "2024-01-15T10:30:00")
    private LocalDateTime placedAt;
    
    @Schema(description = "List of items in the order")
    private List<OrderItemResponse> items;

    @Data
    @Builder
    @Schema(description = "Individual order item details")
    public static class OrderItemResponse {
        @Schema(description = "Product ID", example = "1")
        private Long productId;
        
        @Schema(description = "Product name", example = "Organic Apples")
        private String productName;
        
        @Schema(description = "Quantity ordered", example = "5")
        private Integer quantity;
        
        @Schema(description = "Unit price", example = "5.99")
        private BigDecimal unitPrice;
        
        @Schema(description = "Subtotal (quantity * unitPrice)", example = "29.95")
        private BigDecimal subtotal;
    }
}
