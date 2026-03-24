package com.smartgrocery.controller;

import com.smartgrocery.entity.User;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.InventoryService;
import com.smartgrocery.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.smartgrocery.enums.Role;
import com.smartgrocery.repository.UserRepository;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final MessageService messageService;
    private final AuthService authService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User manager = getCurrentUser(userDetails);
        model.addAttribute("user", manager);
        model.addAttribute("unreadMessages", messageService.countUnread(manager.getId()));
        model.addAttribute("expiringAlerts", inventoryService.getExpiringStock().size());
        model.addAttribute("criticalAlerts", inventoryService.getCriticalStock().size());
        model.addAttribute("ordersToLoad", inventoryService.getOrdersToLoad().size());
        return "inventory/dashboard";
    }

    @GetMapping("/messages")
    public String messages(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User manager = getCurrentUser(userDetails);
        // Mark all unread messages as read when viewing
        messageService.markAllAsRead(manager.getId());
        model.addAttribute("messages", messageService.getInbox(manager.getId()));
        model.addAttribute("sentMessages", messageService.getSent(manager.getId()));
        model.addAttribute("unreadCount", messageService.countUnread(manager.getId()));
        model.addAttribute("user", manager);
        return "inventory/messages";
    }

    @GetMapping("/receive-goods")
    public String receiveGoods(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User manager = getCurrentUser(userDetails);
        model.addAttribute("approvedProducts", inventoryService.getApprovedSupplierProducts());
        model.addAttribute("messages", inventoryService.getMessages(manager.getId()));
        return "inventory/receive-goods";
    }

    @PostMapping("/supplier-products/{id}/confirm-receipt")
    public String confirmReceipt(@PathVariable Long id,
            @RequestParam(required = false, defaultValue = "General Warehouse") String location,
            RedirectAttributes redirectAttributes) {
        try {
            inventoryService.confirmReceipt(id, location);
            redirectAttributes.addFlashAttribute("success", "Receipt confirmed and stock updated");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/receive-goods";
    }

    @GetMapping("/load-orders")
    public String loadOrders(Model model) {
        model.addAttribute("orders", inventoryService.getOrdersToLoad());
        return "inventory/load-orders";
    }

    @PostMapping("/orders/{id}/loaded")
    public String markLoaded(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inventoryService.markOrderLoaded(id);
            redirectAttributes.addFlashAttribute("success", "Order marked as out for delivery");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventory/load-orders";
    }

    @GetMapping("/stock")
    public String stockOverview(Model model) {
        model.addAttribute("stocks", inventoryService.getAllStock());
        return "inventory/stock-audit";
    }

    @GetMapping("/stock/expiring")
    public String expiringStock(Model model) {
        model.addAttribute("alerts", inventoryService.getExpiringStock());
        model.addAttribute("type", "Expiring Soon");
        return "inventory/stock-audit";
    }

    @GetMapping("/stock/critical")
    public String criticalStock(Model model) {
        model.addAttribute("alerts", inventoryService.getCriticalStock());
        model.addAttribute("type", "Critical Stock");
        return "inventory/stock-audit";
    }

    @PostMapping("/send-message-to-admin")
    public String sendMessageToAdmin(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String message,
            @RequestParam(required = false) String subject,
            RedirectAttributes redirectAttributes) {
        try {
            User inventoryManager = getCurrentUser(userDetails);
            User admin = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Admin not found"));

            com.smartgrocery.dto.request.MessageRequest req = new com.smartgrocery.dto.request.MessageRequest();
            req.setReceiverId(admin.getId());
            req.setSubject(subject != null && !subject.isBlank() ? subject : "Inventory Status Update");
            req.setBody(message);
            req.setRefType("INVENTORY_STATUS");

            messageService.sendMessage(inventoryManager, req);
            redirectAttributes.addFlashAttribute("success", "\u2705 Message sent to Admin successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send message: " + e.getMessage());
        }
        return "redirect:/inventory/messages";
    }

    @PostMapping("/messages/reply")
    public String replyToMessage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long receiverId,
            @RequestParam(required = false) String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        User manager = getCurrentUser(userDetails);
        com.smartgrocery.dto.request.MessageRequest request = new com.smartgrocery.dto.request.MessageRequest();
        request.setReceiverId(receiverId);
        request.setSubject(subject != null && !subject.isBlank() ? subject : "Reply");
        request.setBody(body);
        messageService.sendMessage(manager, request);
        redirectAttributes.addFlashAttribute("success", "\u2705 Reply sent successfully!");
        return "redirect:/inventory/messages";
    }
}
