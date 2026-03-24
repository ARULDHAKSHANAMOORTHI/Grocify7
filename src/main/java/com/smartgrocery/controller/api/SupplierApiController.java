package com.smartgrocery.controller.api;

import com.smartgrocery.dto.request.SupplierProductRequest;
import com.smartgrocery.dto.response.ApiResponse;
import com.smartgrocery.entity.User;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/supplier")
@RequiredArgsConstructor
@Tag(name = "Supplier", description = "Supplier module - Submit products, manage inventory, and track payments")
public class SupplierApiController {

    private final SupplierService supplierService;
    private final AuthService authService;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get supplier dashboard", description = "Get supplier dashboard with submission status")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Dashboard data retrieved")
    })
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User supplier = getCurrentUser(userDetails);
        return ResponseEntity.ok(supplierService.getMySubmissions(supplier.getId()));
    }

    @GetMapping("/submissions")
    @Operation(summary = "Get my product submissions", description = "Get all product submissions made by the supplier")
    public ResponseEntity<?> getMySubmissions(@AuthenticationPrincipal UserDetails userDetails) {
        User supplier = getCurrentUser(userDetails);
        return ResponseEntity.ok(supplierService.getMySubmissions(supplier.getId()));
    }

    @PostMapping("/products")
    @Operation(
        summary = "Submit a new product",
        description = """
            Submit a new product for admin approval. Image upload is optional and can be done separately
            using `POST /api/v1/supplier/products/{id}/image` after submission.

            **Example body:**
            ```json
            {
              "name": "Fresh Apples",
              "description": "Organic red apples from local farm",
              "quantity": 100,
              "expiryDate": "2026-12-31",
              "transportMode": "COMPANY",
              "vehicleType": "REFRIGERATED",
              "location": "Chennai Warehouse A",
              "pricePerUnit": 80.00
            }
            ```
            """)
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product submitted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid product submission")
    })
    public ResponseEntity<?> submitProduct(@AuthenticationPrincipal UserDetails userDetails,
                                          @Valid @RequestBody SupplierProductRequest request) {
        try {
            User supplier = getCurrentUser(userDetails);
            supplierService.submitProduct(supplier, request, null);
            return ResponseEntity.ok(ApiResponse.success("Product submitted for review"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping(value = "/products/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload product image", description = "Upload an image for an already-submitted product")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Image uploaded successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Image upload failed")
    })
    public ResponseEntity<?> uploadProductImage(
            @Parameter(description = "Supplier Product ID") @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        try {
            supplierService.uploadProductImage(id, image);
            return ResponseEntity.ok(ApiResponse.success("Image uploaded successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/payments")
    @Operation(summary = "Get payment history", description = "Get payment history for sold products")
    public ResponseEntity<?> getPaymentHistory(@AuthenticationPrincipal UserDetails userDetails) {
        User supplier = getCurrentUser(userDetails);
        return ResponseEntity.ok(supplierService.getMyPayments(supplier.getId()));
    }

    @GetMapping("/payments/{id}")
    @Operation(summary = "Get payment details", description = "Get details of a specific payment")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Payment details retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Payment not found")
    })
    public ResponseEntity<?> getPaymentDetails(@Parameter(description = "Payment ID") @PathVariable Long id) {
        try {
            // Get payment by ID - for now return payment history
            var payments = supplierService.getMyPayments(null);
            return ResponseEntity.ok(payments);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
