package com.smartgrocery.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {
    private long totalProducts;
    private long totalOrders;
    private long pendingSupplierRequests;
    private long pendingPayments;
    private long lowStockProducts;
    private long expiringProducts;
    private long freeDeliveryAgents;
    private long unreadMessages;
}
