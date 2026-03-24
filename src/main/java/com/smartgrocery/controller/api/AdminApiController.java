package com.smartgrocery.controller.api;

import com.smartgrocery.dto.request.MessageRequest;
import com.smartgrocery.dto.request.PublishProductRequest;
import com.smartgrocery.dto.response.ApiResponse;
import com.smartgrocery.entity.User;
import com.smartgrocery.enums.Role;
import com.smartgrocery.repository.UserRepository;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.AdminService;
import com.smartgrocery.service.InventoryService;
import com.smartgrocery.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin module - Manage suppliers, products, orders, and system operations")
public class AdminApiController {

    private final AdminService adminService;
    private final InventoryService inventoryService;
    private final AuthService authService;
    private final MessageService messageService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    // =====================================================================
    // DASHBOARD
    // =====================================================================

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard", description = "Get admin dashboard with system statistics")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully")
    })
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User admin = getCurrentUser(userDetails);
        return ResponseEntity.ok(adminService.getDashboard(admin.getId()));
    }

    // =====================================================================
    // FLOW 1: SUPPLIER → ADMIN → INVENTORY (New Arrivals)
    // Step 1: Supplier submits → Step 2: Admin reviews → Step 3: Admin approves
    // → Step 4: Admin notifies Inventory → Step 5: Inventory confirms receipt
    // → Step 6: Admin publishes to shop → Step 7: Admin pays supplier
    // =====================================================================

    @GetMapping("/supplier-products")
    @Operation(
        summary = "STEP 2 — View all supplier submissions",
        description = "Get all supplier product submissions (PENDING/APPROVED/RECEIVED/PAID). Use this to find the product `id` to approve.")
    public ResponseEntity<?> getAllSupplierProducts() {
        return ResponseEntity.ok(adminService.getAllSupplierProducts());
    }

    @PutMapping("/supplier-products/{id}/approve")
    @Operation(
        summary = "STEP 3 — Approve supplier product",
        description = "Approve a supplier product submission. After approval, notify inventory manager using the notify endpoint.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product approved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<?> approveSupplierProduct(
            @Parameter(description = "Supplier Product ID") @PathVariable Long id,
            @Parameter(description = "Optional approval remarks") @RequestParam(required = false) String remarks) {
        try {
            adminService.approveSupplierProduct(id, remarks);
            return ResponseEntity.ok(ApiResponse.success("Product approved. Now use STEP 4 to notify inventory manager."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/supplier-products/{id}/reject")
    @Operation(summary = "Reject supplier product", description = "Reject a supplier product submission with a reason")
    public ResponseEntity<?> rejectSupplierProduct(
            @Parameter(description = "Supplier Product ID") @PathVariable Long id,
            @Parameter(description = "Rejection reason (required)") @RequestParam String remarks) {
        try {
            adminService.rejectSupplierProduct(id, remarks);
            return ResponseEntity.ok(ApiResponse.success("Product rejected"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/notify-inventory")
    @Operation(
        summary = "STEP 4 — Notify Inventory Manager about new arrivals",
        description = """
            Admin sends a message to the Inventory Manager to inform them that new goods from supplier have been approved and need to be received.
            
            **How to use:**
            1. First call `GET /api/v1/admin/inventory-managers` to get the Inventory Manager's `receiverId`
            2. Send a message with the supplier product details
            
            **Example body:**
            ```json
            {
              "receiverId": 3,
              "subject": "New Goods Arrived - Fresh Apples",
              "body": "Goods from supplier have been approved. Please receive 100 KG of Fresh Apples at General Warehouse.",
              "refType": "SUPPLIER_ARRIVAL"
            }
            ```
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Inventory manager notified successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Failed to send notification")
    })
    public ResponseEntity<?> notifyInventoryManager(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody MessageRequest request) {
        try {
            User admin = getCurrentUser(userDetails);
            messageService.sendMessage(admin, request);
            return ResponseEntity.ok(ApiResponse.success("Inventory manager notified. They will confirm receipt and update warehouse stock."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/inventory-managers")
    @Operation(
        summary = "Get all inventory managers",
        description = "Get the list of inventory managers to use as `receiverId` when sending notifications")
    public ResponseEntity<?> getInventoryManagers() {
        return ResponseEntity.ok(userRepository.findByRole(Role.INVENTORY_MANAGER));
    }

    @PutMapping("/supplier-products/{id}/mark-received")
    @Operation(
        summary = "STEP 5 (Alt) — Mark supplier product as received by Admin",
        description = """
            Admin manually marks an approved supplier product as received in the warehouse.
            This also updates warehouse stock automatically.
            
            Note: Normally the Inventory Manager does this via `PUT /api/v1/inventory/supplier-products/{id}/confirm-receipt`
            This endpoint is the admin override.
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product marked as received, warehouse stock updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Failed to mark as received")
    })
    public ResponseEntity<?> markSupplierProductReceived(
            @Parameter(description = "Supplier Product ID") @PathVariable Long id) {
        try {
            inventoryService.confirmReceipt(id, "General Warehouse");
            return ResponseEntity.ok(ApiResponse.success("Product received into warehouse stock. Now use STEP 6 to publish to shop."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/publish-product")
    @Operation(
        summary = "STEP 6 — Publish product to shop catalog",
        description = """
            After inventory confirms receipt, admin publishes the product to the customer shop.
            
            **How to use:**
            1. Get the `supplierProductId` from `GET /api/v1/admin/supplier-products`
            2. Set price, name, stock, and category
            
            **Example body:**
            ```json
            {
              "supplierProductId": 1,
              "name": "Fresh Apples",
              "description": "Organic red apples, freshly arrived",
              "price": 150.00,
              "minQuantity": 1,
              "maxQuantity": 10,
              "initialStock": 100,
              "category": "FRUITS"
            }
            ```
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product published to shop successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Publish failed")
    })
    public ResponseEntity<?> publishProduct(@Valid @RequestBody PublishProductRequest request) {
        try {
            adminService.publishProduct(request);
            return ResponseEntity.ok(ApiResponse.success("Product published to shop! Customers can now buy it."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/supplier-products/{id}/pay")
    @Operation(
        summary = "STEP 7 — Pay supplier for received products",
        description = "Process payment to supplier after goods have been received into warehouse")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment processed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Payment processing failed")
    })
    public ResponseEntity<?> paySupplier(
            @Parameter(description = "Supplier Product ID") @PathVariable Long id,
            @RequestParam(defaultValue = "Bank Transfer") String paymentMethod,
            @RequestParam(defaultValue = "TXN-001") String transactionId) {
        try {
            adminService.paySupplier(id, paymentMethod, transactionId);
            return ResponseEntity.ok(ApiResponse.success("Payment processed successfully. Supplier invoice generated."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // =====================================================================
    // FLOW 2: CUSTOMER ORDER → INVENTORY → DELIVERY
    // Step 1: Customer places order → Step 2: Admin sees orders
    // → Step 3: Admin notifies Inventory to load → Step 4: Inventory loads
    // → Step 5: Admin assigns delivery agent → Step 6: Delivery agent delivers
    // =====================================================================

    @GetMapping("/orders")
    @Operation(
        summary = "STEP 2 — View all customer orders",
        description = "Get all customer orders. Orders with status CONFIRMED are ready to be sent to inventory for loading.")
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    @PostMapping("/orders/{id}/notify-inventory-to-load")
    @Operation(
        summary = "STEP 3 — Notify Inventory to load/pack an order",
        description = """
            Admin sends a message to the Inventory Manager to pack and load a specific customer order.
            
            **How to use:**
            1. Get order `id` from `GET /api/v1/admin/orders`
            2. Get inventory manager `receiverId` from `GET /api/v1/admin/inventory-managers`
            3. Send the notification
            
            After this, the Inventory Manager uses `PUT /api/v1/inventory/orders/{id}/loaded` to mark it loaded.
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Inventory notified to load the order"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Failed to notify")
    })
    public ResponseEntity<?> notifyInventoryToLoad(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Parameter(description = "Inventory Manager's user ID") @RequestParam Long inventoryManagerId) {
        try {
            User admin = getCurrentUser(userDetails);
            User inventoryManager = userRepository.findById(inventoryManagerId)
                    .orElseThrow(() -> new RuntimeException("Inventory manager not found"));

            MessageRequest msg = new MessageRequest();
            msg.setReceiverId(inventoryManager.getId());
            msg.setSubject("Order #" + id + " - Ready to Load");
            msg.setBody("Please pack and load Order #" + id + " for delivery. Mark it as loaded once done.");
            msg.setRefType("ORDER_LOADING");
            msg.setRefId(id);

            messageService.sendMessage(admin, msg);
            return ResponseEntity.ok(ApiResponse.success("Inventory manager notified to load Order #" + id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/delivery-agents/free")
    @Operation(
        summary = "STEP 5 — Get available delivery agents",
        description = "Get list of delivery agents who are currently free and can be assigned to an order")
    public ResponseEntity<?> getFreeDeliveryAgents() {
        return ResponseEntity.ok(adminService.getFreeDeliveryAgents());
    }

    @PostMapping("/orders/{id}/assign-agent")
    @Operation(
        summary = "STEP 5 — Assign delivery agent to order",
        description = """
            Assign a free delivery agent to a loaded order for delivery.
            
            **How to use:**
            1. Get order `id` from `GET /api/v1/admin/orders`
            2. Get `agentId` from `GET /api/v1/admin/delivery-agents/free`
            3. Assign the agent
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Agent assigned successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Assignment failed")
    })
    public ResponseEntity<?> assignDeliveryAgent(
            @Parameter(description = "Order ID") @PathVariable Long id,
            @Parameter(description = "Delivery Agent user ID") @RequestParam Long agentId) {
        try {
            adminService.assignDeliveryAgent(id, agentId);
            return ResponseEntity.ok(ApiResponse.success("Delivery agent assigned to order #" + id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // =====================================================================
    // MESSAGES & STOCK MONITORING
    // =====================================================================

    @GetMapping("/messages")
    @Operation(
        summary = "Admin inbox — messages from Inventory",
        description = "Read messages sent by Inventory Manager (e.g., goods received confirmations, stock updates)")
    public ResponseEntity<?> getAdminMessages(@AuthenticationPrincipal UserDetails userDetails) {
        User admin = getCurrentUser(userDetails);
        return ResponseEntity.ok(messageService.getInbox(admin.getId()));
    }

    @GetMapping("/stock-alerts/expiring")
    @Operation(summary = "Get expiring stock alerts", description = "Get products expiring soon")
    public ResponseEntity<?> getExpiringStock() {
        return ResponseEntity.ok(inventoryService.getExpiringStock());
    }

    @GetMapping("/stock-alerts/critical")
    @Operation(summary = "Get critical stock alerts", description = "Get products with critical/low stock levels")
    public ResponseEntity<?> getCriticalStock() {
        return ResponseEntity.ok(inventoryService.getCriticalStock());
    }
}


