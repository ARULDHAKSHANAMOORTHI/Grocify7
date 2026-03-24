package com.smartgrocery.controller.api;

import com.smartgrocery.dto.request.CartItemRequest;
import com.smartgrocery.dto.request.OrderRequest;
import com.smartgrocery.dto.request.PaymentRequest;
import com.smartgrocery.dto.response.ApiResponse;
import com.smartgrocery.entity.User;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.CustomerService;
import com.smartgrocery.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Customer module - Browse products, manage cart, place orders, and track history")
public class CustomerApiController {

    private final CustomerService customerService;
    private final ProductService productService;
    private final AuthService authService;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    // =====================================================================
    // PRODUCTS — Browse shop
    // =====================================================================

    @GetMapping("/products")
    @Operation(
        summary = "View all active products",
        description = "Get all products available in the shop. Use this to find a `productId` before adding to cart.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.ok(productService.getAllActiveProducts());
    }

    @GetMapping("/products/search")
    @Operation(
        summary = "Search products by name",
        description = "Search for products by keyword in name or description. Example: type `apple` to find Apple products.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search results retrieved")
    })
    public ResponseEntity<?> searchProducts(
            @Parameter(description = "Product name or keyword to search", example = "apple") @RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchProducts(keyword));
    }

    @GetMapping("/cart")
    @Operation(summary = "View shopping cart", description = "Get current user's shopping cart items and total")
    public ResponseEntity<?> viewCart(@AuthenticationPrincipal UserDetails userDetails) {
        User customer = getCurrentUser(userDetails);
        return ResponseEntity.ok(customerService.getOrCreateCart(customer));
    }

    @PostMapping("/cart/add")
    @Operation(summary = "Add item to cart", description = "Add a product to the customer's shopping cart")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Item added to cart successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid cart item request")
    })
    public ResponseEntity<?> addToCart(@AuthenticationPrincipal UserDetails userDetails,
                                       @Valid @RequestBody CartItemRequest request) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.addToCart(customer, request);
            return ResponseEntity.ok(ApiResponse.success("Item added to cart successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/cart/items/{id}")
    @Operation(summary = "Remove item from cart", description = "Remove a specific item from the shopping cart")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Item removed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    public ResponseEntity<?> removeCartItem(@Parameter(description = "Cart Item ID") @PathVariable Long id,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.removeCartItem(id, customer);
            return ResponseEntity.ok(ApiResponse.success("Item removed successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/orders")
    @Operation(summary = "Place a new order", description = "Place a new order from items in the shopping cart")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Order placed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid order request")
    })
    public ResponseEntity<?> placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                                        @Valid @RequestBody OrderRequest request) {
        try {
            User customer = getCurrentUser(userDetails);
            var order = customerService.placeOrder(customer, request);
            return ResponseEntity.ok(order);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/orders/{id}/payment")
    @Operation(summary = "Make payment for order", description = "Process payment for a placed order")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment processed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Payment processing failed")
    })
    public ResponseEntity<?> makePayment(@Parameter(description = "Order ID") @PathVariable Long id,
                                         @AuthenticationPrincipal UserDetails userDetails,
                                         @Valid @RequestBody PaymentRequest request) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.makePayment(id, customer, request);
            return ResponseEntity.ok(ApiResponse.success("Payment successful! Your order is confirmed."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/orders")
    @Operation(summary = "Get order history", description = "Retrieve all orders placed by the current customer")
    public ResponseEntity<?> orderHistory(@AuthenticationPrincipal UserDetails userDetails) {
        User customer = getCurrentUser(userDetails);
        return ResponseEntity.ok(customerService.getOrderHistory(customer.getId()));
    }
}
