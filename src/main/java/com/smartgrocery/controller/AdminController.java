package com.smartgrocery.controller;

import com.smartgrocery.dto.request.MessageRequest;
import com.smartgrocery.dto.request.PublishProductRequest;
import com.smartgrocery.entity.SupplierPayment;
import com.smartgrocery.entity.SupplierProduct;
import com.smartgrocery.entity.User;
import com.smartgrocery.enums.ProductCategory;
import com.smartgrocery.enums.Role;
import com.smartgrocery.repository.UserRepository;
import com.smartgrocery.service.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.xhtmlrenderer.pdf.ITextRenderer;
import java.math.RoundingMode;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final MessageService messageService;
    private final InventoryService inventoryService;
    private final AuthService authService;
    private final UserRepository userRepository;

    private User getCurrentUser(UserDetails userDetails) {
        return authService.getCurrentUser(userDetails.getUsername());
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User admin = getCurrentUser(userDetails);
        model.addAttribute("dashboard", adminService.getDashboard(admin.getId()));
        model.addAttribute("user", admin);
        return "admin/dashboard";
    }

    @GetMapping("/supplier-requests")
    public String supplierRequests(Model model) {
        model.addAttribute("products", adminService.getAllSupplierProducts());
        return "admin/supplier-requests";
    }

    @PostMapping("/supplier-products/{id}/approve")
    public String approve(@PathVariable Long id,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {
        adminService.approveSupplierProduct(id, remarks);
        redirectAttributes.addFlashAttribute("success", "Product approved successfully");
        return "redirect:/admin/supplier-requests";
    }

    @PostMapping("/supplier-products/{id}/reject")
    public String reject(@PathVariable Long id,
            @RequestParam String remarks,
            RedirectAttributes redirectAttributes) {
        adminService.rejectSupplierProduct(id, remarks);
        redirectAttributes.addFlashAttribute("success", "Product rejected");
        return "redirect:/admin/supplier-requests";
    }

    @PostMapping("/supplier-products/{id}/pay")
    public String paySupplier(@PathVariable Long id,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId,
            RedirectAttributes redirectAttributes) {
        try {
            SupplierPayment payment = adminService.paySupplier(id, paymentMethod, transactionId);
            return "redirect:/admin/supplier-payments/" + payment.getId() + "/invoice";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/supplier-requests";
        }
    }

    @GetMapping("/supplier-payments/{id}/invoice")
    public String viewInvoice(@PathVariable Long id, Model model) {
        model.addAttribute("payment", adminService.getSupplierPayment(id));
        return "admin/supplier-invoice";
    }

    // View invoice by SupplierProduct ID (used from supplier-requests page)
    @GetMapping("/supplier-products/{id}/invoice")
    public String viewInvoiceByProduct(@PathVariable Long id, Model model) {
        model.addAttribute("payment", adminService.getSupplierPaymentByProductId(id));
        return "admin/supplier-invoice";
    }

    @GetMapping("/supplier-payments/{id}/invoice/pdf")
    public void downloadInvoicePdf(@PathVariable Long id, HttpServletResponse response) {
        try {
            SupplierPayment p = adminService.getSupplierPayment(id);
            String xhtml = buildInvoiceXhtml(p);
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"SGM-INV-" + String.format("%05d", p.getId()) + ".pdf\"");
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(xhtml);
            renderer.layout();
            renderer.createPDF(response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed: " + e.getMessage(), e);
        }
    }

    private String buildInvoiceXhtml(SupplierPayment p) {
        SupplierProduct sp = p.getSupplierProduct();
        User supplier = p.getSupplier();
        String invoiceNo = String.format("SGM-INV-%05d", p.getId());
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
        String method = p.getPaymentMethod() != null ? esc(p.getPaymentMethod()) : "-";
        String txnId = p.getTransactionId() != null ? esc(p.getTransactionId()) : "-";
        String paidAt = p.getPaidAt() != null ? p.getPaidAt().format(fmt) : "-";
        String total = p.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String ppu = sp.getPricePerUnit().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String phone = supplier.getPhone() != null
                ? "<tr><td class=\"lbl\">Phone</td><td>" + esc(supplier.getPhone()) + "</td></tr>"
                : "";
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">"
                +
                "<html xmlns=\"http://www.w3.org/1999/xhtml\"><head>" +
                "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\"/>" +
                "<title>" + invoiceNo + "</title>" +
                "<style type=\"text/css\">" +
                "body{font-family:Arial,sans-serif;font-size:11pt;color:#222;margin:28pt;}" +
                ".hdr{background:#2c3e50;color:#fff;padding:14pt 18pt;margin-bottom:16pt;}" +
                ".hdr h1{margin:0;font-size:17pt;}" +
                ".hdr p{margin:3pt 0 0 0;font-size:9pt;color:#bdc3c7;}" +
                ".inv{font-size:13pt;color:#27ae60;font-weight:bold;margin-bottom:14pt;}" +
                ".sec{font-size:10pt;font-weight:bold;color:#2c3e50;border-bottom:1pt solid #ccc;padding-bottom:3pt;margin:14pt 0 7pt 0;}"
                +
                "table{width:100%;border-collapse:collapse;margin-bottom:6pt;}" +
                "td{padding:4pt 6pt;}" +
                ".lbl{font-weight:bold;color:#555;width:36%;}" +
                ".tot td{font-size:12pt;font-weight:bold;color:#27ae60;border-top:2pt solid #27ae60;padding-top:7pt;}" +
                ".ok{background:#d4edda;color:#155724;padding:2pt 8pt;}" +
                ".foot{margin-top:26pt;text-align:center;font-size:8pt;color:#888;border-top:1pt solid #ddd;padding-top:8pt;}"
                +
                "</style></head><body>" +
                "<div class=\"hdr\"><h1>Smart Grocery</h1><p>Supplier Payment Invoice</p></div>" +
                "<div class=\"inv\">Invoice # " + invoiceNo + "</div>" +
                "<div class=\"sec\">Supplier Details</div>" +
                "<table><tbody>" +
                "<tr><td class=\"lbl\">Name</td><td>" + esc(supplier.getName()) + "</td></tr>" +
                "<tr><td class=\"lbl\">Email</td><td>" + esc(supplier.getEmail()) + "</td></tr>" +
                phone +
                "</tbody></table>" +
                "<div class=\"sec\">Product Details</div>" +
                "<table><tbody>" +
                "<tr><td class=\"lbl\">Product Name</td><td>" + esc(sp.getName()) + "</td></tr>" +
                "<tr><td class=\"lbl\">Quantity</td><td>" + sp.getQuantity() + " units</td></tr>" +
                "<tr><td class=\"lbl\">Price per Unit</td><td>Rs. " + ppu + "</td></tr>" +
                "<tr><td class=\"lbl\">Transport Mode</td><td>" + sp.getTransportMode() + "</td></tr>" +
                "<tr class=\"tot\"><td class=\"lbl\">Total Amount</td><td>Rs. " + total + "</td></tr>" +
                "</tbody></table>" +
                "<div class=\"sec\">Payment Details</div>" +
                "<table><tbody>" +
                "<tr><td class=\"lbl\">Payment Method</td><td>" + method + "</td></tr>" +
                "<tr><td class=\"lbl\">Transaction ID</td><td>" + txnId + "</td></tr>" +
                "<tr><td class=\"lbl\">Payment Date</td><td>" + paidAt + "</td></tr>" +
                "<tr><td class=\"lbl\">Status</td><td><span class=\"ok\">COMPLETED</span></td></tr>" +
                "</tbody></table>" +
                "<div class=\"foot\">" +
                "<p>System-generated invoice — Smart Grocery Management System</p>" +
                "<p>Generated on " + java.time.LocalDateTime.now().format(fmt) + "</p>" +
                "</div></body></html>";
    }

    private String esc(String s) {
        if (s == null)
            return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    @GetMapping("/publish-product")
    public String publishProductPage(Model model) {
        model.addAttribute("publishRequest", new PublishProductRequest());
        model.addAttribute("supplierProducts", adminService.getPublishableSupplierProducts());
        return "admin/publish-product";
    }

    @PostMapping("/publish-product")
    public String publishProduct(@Valid @ModelAttribute PublishProductRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.publishProduct(request);
            redirectAttributes.addFlashAttribute("success", "Product published successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/publish-product";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", adminService.getAllOrders());
        model.addAttribute("agents", adminService.getFreeDeliveryAgents());
        return "admin/assign-delivery";
    }

    @PostMapping("/orders/{id}/assign-agent")
    public String assignAgent(@PathVariable Long id,
            @RequestParam Long agentId,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.assignDeliveryAgent(id, agentId);
            redirectAttributes.addFlashAttribute("success", "Delivery agent assigned");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/manage-products")
    public String manageProducts(Model model) {
        model.addAttribute("products", adminService.getAllPublishedProducts());
        model.addAttribute("categories", ProductCategory.values());
        return "admin/manage-products";
    }

    @PostMapping("/products/{id}/update-category")
    public String updateProductCategory(@PathVariable Long id,
            @RequestParam ProductCategory category,
            RedirectAttributes redirectAttributes) {
        try {
            adminService.updateProductCategory(id, category);
            redirectAttributes.addFlashAttribute("success", "Category updated successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/manage-products";
    }

    @GetMapping("/stock-alerts")
    public String stockAlerts(Model model) {
        model.addAttribute("expiringStock", inventoryService.getExpiringStock());
        model.addAttribute("criticalStock", inventoryService.getCriticalStock());
        return "admin/stock-alerts";
    }

    @GetMapping("/messages")
    public String messages(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User admin = getCurrentUser(userDetails);
        // Mark all unread messages as read when viewing
        messageService.markAllAsRead(admin.getId());
        model.addAttribute("messages", messageService.getInbox(admin.getId()));
        model.addAttribute("sentMessages", messageService.getSent(admin.getId()));
        model.addAttribute("user", admin);
        model.addAttribute("inventoryManagers", userRepository.findByRole(Role.INVENTORY_MANAGER));
        model.addAttribute("suppliers", userRepository.findByRole(Role.SUPPLIER));
        return "admin/messages";
    }

    @PostMapping("/messages/send")
    public String sendMessage(@AuthenticationPrincipal UserDetails userDetails,
            @ModelAttribute MessageRequest request,
            RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser(userDetails);
        messageService.sendMessage(admin, request);
        redirectAttributes.addFlashAttribute("success", "Message sent");
        return "redirect:/admin/messages";
    }

    @PostMapping("/messages/reply")
    public String replyToMessage(@AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long receiverId,
            @RequestParam(required = false) String subject,
            @RequestParam String body,
            RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser(userDetails);
        MessageRequest request = new MessageRequest();
        request.setReceiverId(receiverId);
        request.setSubject(subject != null && !subject.isBlank() ? subject : "Reply");
        request.setBody(body);
        messageService.sendMessage(admin, request);
        redirectAttributes.addFlashAttribute("success", "\u2705 Reply sent successfully!");
        return "redirect:/admin/messages";
    }

    @PostMapping("/supplier-products/{id}/mark-received")
    public String markReceived(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inventoryService.confirmReceipt(id, "General Warehouse");
            redirectAttributes.addFlashAttribute("success",
                    "Product marked as received. Pay Supplier button is now available!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/supplier-requests";
    }
}
