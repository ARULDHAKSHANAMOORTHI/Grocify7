package com.smartgrocery.controller;

import com.smartgrocery.dto.request.SupplierProductRequest;
import com.smartgrocery.entity.User;
import com.smartgrocery.enums.Role;
import com.smartgrocery.repository.UserRepository;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.MessageService;
import com.smartgrocery.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/supplier")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;
    private final AuthService authService;
    private final MessageService messageService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User supplier = getCurrentUser(userDetails);
        model.addAttribute("user", supplier);
        model.addAttribute("submissions", supplierService.getMySubmissions(supplier.getId()));
        model.addAttribute("unreadMessages", messageService.countUnread(supplier.getId()));
        return "supplier/dashboard";
    }

    @GetMapping("/add-product")
    public String addProductPage(Model model) {
        // DON'T add productRequest to model on initial GET - this prevents Thymeleaf
        // from rendering all enum values
        // The form fields will use th:value with safe navigation on the model object
        return "supplier/add-product";
    }

    @PostMapping("/add-product")
    public String addProduct(@AuthenticationPrincipal UserDetails userDetails,
            @Valid @ModelAttribute("productRequest") SupplierProductRequest request,
            BindingResult result,
            @RequestParam(value = "image", required = false) MultipartFile image,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error", "Please fix the errors: " +
                    result.getFieldErrors().stream()
                            .map(e -> e.getField() + " - " + e.getDefaultMessage())
                            .collect(java.util.stream.Collectors.joining(", ")));
            return "supplier/add-product";
        }
        try {
            User supplier = getCurrentUser(userDetails);
            supplierService.submitProduct(supplier, request, image);
            redirectAttributes.addFlashAttribute("success", "Product submitted for review");
            return "redirect:/supplier/dashboard";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "supplier/add-product";
        }
    }

    @GetMapping("/payments")
    public String payments(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User supplier = getCurrentUser(userDetails);
        model.addAttribute("payments", supplierService.getMyPayments(supplier.getId()));
        model.addAttribute("user", supplier);
        return "supplier/payment-history";
    }

    @GetMapping("/payments/{id}/invoice")
    public String viewInvoice(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {
        User supplier = getCurrentUser(userDetails);
        com.smartgrocery.entity.SupplierPayment payment = supplierService.getPaymentById(id);
        // Security: supplier can only view their own invoices
        if (!payment.getSupplier().getId().equals(supplier.getId())) {
            return "redirect:/supplier/payments";
        }
        model.addAttribute("payment", payment);
        return "supplier/supplier-invoice";
    }

    @GetMapping("/messages")
    public String messages(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User supplier = getCurrentUser(userDetails);
        // Mark all unread messages as read when viewing
        messageService.markAllAsRead(supplier.getId());
        model.addAttribute("user", supplier);
        model.addAttribute("messages", messageService.getInbox(supplier.getId()));
        model.addAttribute("sentMessages", messageService.getSent(supplier.getId()));
        model.addAttribute("unreadCount", messageService.countUnread(supplier.getId()));
        return "supplier/messages";
    }

    @PostMapping("/messages/reply")
    public String replyToMessage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long receiverId,
            @RequestParam(required = false) String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        User supplier = getCurrentUser(userDetails);
        com.smartgrocery.dto.request.MessageRequest request = new com.smartgrocery.dto.request.MessageRequest();
        request.setReceiverId(receiverId);
        request.setSubject(subject != null && !subject.isBlank() ? subject : "Reply");
        request.setBody(body);
        messageService.sendMessage(supplier, request);
        redirectAttributes.addFlashAttribute("success", "✅ Reply sent successfully!");
        return "redirect:/supplier/messages";
    }

    @PostMapping("/messages/send")
    public String sendMessageToAdmin(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        try {
            User supplier = getCurrentUser(userDetails);
            User admin = userRepository.findByRole(Role.ADMIN).stream()
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Admin not found"));

            com.smartgrocery.dto.request.MessageRequest request = new com.smartgrocery.dto.request.MessageRequest();
            request.setReceiverId(admin.getId());
            request.setSubject(subject);
            request.setBody(body);
            messageService.sendMessage(supplier, request);
            redirectAttributes.addFlashAttribute("success", "✅ Message sent to Admin successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send message: " + e.getMessage());
        }
        return "redirect:/supplier/messages";
    }
}