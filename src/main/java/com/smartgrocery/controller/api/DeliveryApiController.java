package com.smartgrocery.controller.api;

import com.smartgrocery.dto.response.ApiResponse;
import com.smartgrocery.entity.User;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
@Tag(name = "Delivery", description = "Delivery module - View assignments and track delivery completion")
public class DeliveryApiController {

    private final DeliveryService deliveryService;
    private final AuthService authService;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/assignments")
    @Operation(summary = "Get my assignments", description = "Retrieve all delivery assignments for the current delivery agent")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Assignments retrieved successfully")
    })
    public ResponseEntity<?> getMyAssignments(@AuthenticationPrincipal UserDetails userDetails) {
        User agent = getCurrentUser(userDetails);
        return ResponseEntity.ok(deliveryService.getMyAssignments(agent.getId()));
    }

    @PutMapping("/assignments/{id}/delivered")
    @Operation(summary = "Mark delivery as completed", description = "Mark a delivery assignment as delivered/completed")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Delivery marked as completed"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Delivery assignment not found")
    })
    public ResponseEntity<?> markDelivered(@Parameter(description = "Delivery Assignment ID") @PathVariable Long id) {
        try {
            deliveryService.markDelivered(id);
            return ResponseEntity.ok(ApiResponse.success("Delivery marked as completed"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get delivery dashboard", description = "Get dashboard statistics for delivery agent")
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        User agent = getCurrentUser(userDetails);
        return ResponseEntity.ok(deliveryService.getMyAssignments(agent.getId()));
    }
}
