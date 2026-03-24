package com.smartgrocery.controller.api;

import com.smartgrocery.dto.response.ApiResponse;
import com.smartgrocery.entity.User;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Manager", description = "Inventory Manager module - Manage warehouse stock and order receiving")
public class InventoryApiController {

    private final InventoryService inventoryService;
    private final AuthService authService;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get inventory dashboard", description = "Get inventory dashboard with stock alerts and orders")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully")
    })
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User manager = getCurrentUser(userDetails);
        var dashboard = java.util.Map.ofEntries(
                java.util.Map.entry("expiringAlerts", inventoryService.getExpiringStock().size()),
                java.util.Map.entry("criticalAlerts", inventoryService.getCriticalStock().size()),
                java.util.Map.entry("ordersToLoad", inventoryService.getOrdersToLoad().size())
        );
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/stock")
    @Operation(summary = "Get all stock", description = "Retrieve all warehouse stock information")
    public ResponseEntity<?> getAllStock() {
        return ResponseEntity.ok(inventoryService.getAllStock());
    }

    @GetMapping("/stock/expiring")
    @Operation(summary = "Get expiring stock", description = "Get products that are expiring soon")
    public ResponseEntity<?> getExpiringStock() {
        return ResponseEntity.ok(inventoryService.getExpiringStock());
    }

    @GetMapping("/stock/critical")
    @Operation(summary = "Get critical stock", description = "Get products with critical/low stock levels")
    public ResponseEntity<?> getCriticalStock() {
        return ResponseEntity.ok(inventoryService.getCriticalStock());
    }

    @GetMapping("/orders/pending")
    @Operation(summary = "Get pending orders", description = "Get orders that are ready to be loaded for delivery")
    public ResponseEntity<?> getOrdersToLoad() {
        return ResponseEntity.ok(inventoryService.getOrdersToLoad());
    }

    @PutMapping("/orders/{id}/loaded")
    @Operation(summary = "Mark order as loaded", description = "Mark an order as loaded and ready for delivery")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order marked as loaded"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Order not found")
    })
    public ResponseEntity<?> markOrderLoaded(@PathVariable Long id) {
        try {
            inventoryService.markOrderLoaded(id);
            return ResponseEntity.ok(ApiResponse.success("Order marked as loaded"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/supplier-products/approved")
    @Operation(summary = "Get approved supplier products", description = "Get approved supplier products waiting to be received")
    public ResponseEntity<?> getApprovedSupplierProducts() {
        return ResponseEntity.ok(inventoryService.getApprovedSupplierProducts());
    }

    @PutMapping("/supplier-products/{id}/confirm-receipt")
    @Operation(summary = "Confirm receipt of supplier product", description = "Confirm receipt of a supplier product and update warehouse stock")
    public ResponseEntity<?> confirmReceipt(@PathVariable Long id,
                                           @RequestParam(required = false, defaultValue = "General Warehouse") String location) {
        try {
            inventoryService.confirmReceipt(id, location);
            return ResponseEntity.ok(ApiResponse.success("Receipt confirmed and stock updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
