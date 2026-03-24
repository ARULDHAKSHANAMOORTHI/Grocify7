package com.smartgrocery.controller;

import com.smartgrocery.entity.User;
import com.smartgrocery.enums.Role;
import com.smartgrocery.repository.UserRepository;
import com.smartgrocery.service.AuthService;
import com.smartgrocery.service.DeliveryService;
import com.smartgrocery.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final MessageService messageService;
    private final AuthService authService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User agent = getCurrentUser(userDetails);
        model.addAttribute("user", agent);
        model.addAttribute("assignments", deliveryService.getMyAssignments(agent.getId()));
        return "delivery/dashboard";
    }

    @GetMapping("/my-deliveries")
    public String myDeliveries(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User agent = getCurrentUser(userDetails);
        model.addAttribute("deliveries", deliveryService.getMyAssignments(agent.getId()));
        model.addAttribute("user", agent);
        return "delivery/my-deliveries";
    }

    @PostMapping("/assignments/{id}/delivered")
    public String markDelivered(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            deliveryService.markDelivered(id);
            redirectAttributes.addFlashAttribute("success", "Delivery marked as completed");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/delivery/my-deliveries";
    }

    @GetMapping("/messages")
    public String messages(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User agent = getCurrentUser(userDetails);
        messageService.markAllAsRead(agent.getId());
        model.addAttribute("messages", messageService.getInbox(agent.getId()));
        model.addAttribute("sentMessages", messageService.getSent(agent.getId()));
        model.addAttribute("unreadCount", messageService.countUnread(agent.getId()));
        model.addAttribute("admins", userRepository.findByRole(Role.ADMIN));
        model.addAttribute("inventoryManagers", userRepository.findByRole(Role.INVENTORY_MANAGER));
        model.addAttribute("user", agent);
        return "delivery/messages";
    }

    @PostMapping("/messages/send")
    public String sendMessage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long receiverId,
            @RequestParam(required = false) String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        try {
            User agent = getCurrentUser(userDetails);
            com.smartgrocery.dto.request.MessageRequest req = new com.smartgrocery.dto.request.MessageRequest();
            req.setReceiverId(receiverId);
            req.setSubject(subject != null && !subject.isBlank() ? subject : "Delivery Update");
            req.setBody(body);
            messageService.sendMessage(agent, req);
            redirectAttributes.addFlashAttribute("success", "\u2705 Message sent successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send: " + e.getMessage());
        }
        return "redirect:/delivery/messages";
    }

    @PostMapping("/messages/reply")
    public String replyToMessage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long receiverId,
            @RequestParam(required = false) String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        User agent = getCurrentUser(userDetails);
        com.smartgrocery.dto.request.MessageRequest request = new com.smartgrocery.dto.request.MessageRequest();
        request.setReceiverId(receiverId);
        request.setSubject(subject != null && !subject.isBlank() ? subject : "Reply");
        request.setBody(body);
        messageService.sendMessage(agent, request);
        redirectAttributes.addFlashAttribute("success", "\u2705 Reply sent successfully!");
        return "redirect:/delivery/messages";
    }
}
