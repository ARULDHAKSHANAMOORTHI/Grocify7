package com.smartgrocery.controller;

import com.smartgrocery.dto.request.CartItemRequest;
import com.smartgrocery.dto.request.OrderRequest;
import com.smartgrocery.dto.request.PaymentRequest;
import com.smartgrocery.entity.User;
import com.smartgrocery.enums.ProductCategory;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.CustomerService;
import com.smartgrocery.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final ProductService productService;
    private final AuthService authService;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/customer/shop")
    public String shop(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) ProductCategory category,
                       @AuthenticationPrincipal UserDetails userDetails,
                       Model model) {
        User customer = getCurrentUser(userDetails);
        model.addAttribute("products", productService.searchProducts(keyword, category));
        model.addAttribute("user", customer);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("categories", productService.getAllCategories());
        return "customer/shop";
    }

    @GetMapping("/customer/cart")
    public String viewCart(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User customer = getCurrentUser(userDetails);
        model.addAttribute("cart", customerService.getOrCreateCart(customer));
        model.addAttribute("user", customer);
        return "customer/cart";
    }

    @PostMapping("/customer/cart")
    public String addToCart(@AuthenticationPrincipal UserDetails userDetails,
                            @Valid @ModelAttribute CartItemRequest request,
                            RedirectAttributes redirectAttributes) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.addToCart(customer, request);
            redirectAttributes.addFlashAttribute("success", "Added to cart");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/shop";
    }

    @PostMapping("/customer/cart/items/{id}/remove")
    public String removeCartItem(@PathVariable Long id,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.removeCartItem(id, customer);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/cart";
    }

    @PostMapping("/customer/cart/items/{id}/update-quantity")
    public String updateCartItemQuantity(@PathVariable Long id,
                                        @RequestParam int quantity,
                                        @AuthenticationPrincipal UserDetails userDetails,
                                        RedirectAttributes redirectAttributes) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.updateCartItemQuantity(id, quantity, customer);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User customer = getCurrentUser(userDetails);
        model.addAttribute("cart", customerService.getOrCreateCart(customer));
        model.addAttribute("orderRequest", new OrderRequest());
        model.addAttribute("user", customer);
        return "customer/checkout";
    }

    @PostMapping("/customer/orders")
    public String placeOrder(@AuthenticationPrincipal UserDetails userDetails,
                             @Valid @ModelAttribute("orderRequest") OrderRequest request,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            User customer = getCurrentUser(userDetails);
            model.addAttribute("cart", customerService.getOrCreateCart(customer));
            model.addAttribute("user", customer);
            String errorMsg = bindingResult.getFieldErrors().stream()
                    .map(fe -> fe.getDefaultMessage())
                    .findFirst().orElse("Invalid input");
            model.addAttribute("error", errorMsg);
            return "customer/checkout";
        }
        try {
            User customer = getCurrentUser(userDetails);
            var order = customerService.placeOrder(customer, request);
            return "redirect:/customer/orders/" + order.getId() + "/pay";
        } catch (RuntimeException e) {
            User customer = getCurrentUser(userDetails);
            model.addAttribute("cart", customerService.getOrCreateCart(customer));
            model.addAttribute("user", customer);
            model.addAttribute("error", e.getMessage());
            return "customer/checkout";
        }
    }

    @GetMapping("/customer/orders/{id}/pay")
    public String payPage(@PathVariable Long id, Model model) {
        model.addAttribute("orderId", id);
        model.addAttribute("paymentRequest", new PaymentRequest());
        return "customer/checkout";
    }

    @PostMapping("/customer/orders/{id}/pay")
    public String makePayment(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              @ModelAttribute PaymentRequest request,
                              RedirectAttributes redirectAttributes) {
        try {
            User customer = getCurrentUser(userDetails);
            customerService.makePayment(id, customer, request);
            return "redirect:/customer/orders/" + id + "/invoice";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customer/orders/" + id + "/pay";
        }
    }

    @GetMapping("/customer/orders/{id}/invoice")
    public String viewInvoice(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        try {
            User customer = getCurrentUser(userDetails);
            var order = customerService.getOrderForInvoice(id, customer.getId());
            var payment = customerService.getPaymentByOrderId(id).orElse(null);
            model.addAttribute("order", order);
            model.addAttribute("payment", payment);
            model.addAttribute("user", customer);
            return "customer/invoice";
        } catch (RuntimeException e) {
            return "redirect:/customer/orders";
        }
    }

    @GetMapping("/customer/orders")
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User customer = getCurrentUser(userDetails);
        model.addAttribute("orders", customerService.getOrderHistory(customer.getId()));
        model.addAttribute("user", customer);
        return "customer/order-history";
    }
}
