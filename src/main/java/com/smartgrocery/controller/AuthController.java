package com.smartgrocery.controller;

import com.smartgrocery.dto.request.RegisterRequest;
import com.smartgrocery.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        // Redirect to role-based dashboard
        var authorities = authentication.getAuthorities();
        for (GrantedAuthority auth : authorities) {
            String role = auth.getAuthority();
            return switch (role) {
                case "ROLE_ADMIN" -> "redirect:/admin/dashboard";
                case "ROLE_SUPPLIER" -> "redirect:/supplier/dashboard";
                case "ROLE_INVENTORY_MANAGER" -> "redirect:/inventory/dashboard";
                case "ROLE_DELIVERY_AGENT" -> "redirect:/delivery/dashboard";
                case "ROLE_CUSTOMER" -> "redirect:/customer/shop";
                default -> "redirect:/login";
            };
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) model.addAttribute("error", "Invalid email or password");
        if (logout != null) model.addAttribute("message", "You have been logged out");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        // DON'T add registerRequest to model on initial GET - this prevents Thymeleaf from rendering all enum values
        // The form fields will use th:value with safe navigation on the model object
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest request,
                           BindingResult result,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        if (result.hasErrors()) {
            String errorMsg = result.getFieldErrors().stream()
                .map(e -> e.getDefaultMessage())
                .findFirst().orElse("Please fix the errors below");
            model.addAttribute("error", errorMsg);
            model.addAttribute("registerRequest", request);
            return "auth/register";
        }
        try {
            authService.register(request);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
}
