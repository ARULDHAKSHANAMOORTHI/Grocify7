package com.smartgrocery.service;

import com.smartgrocery.dto.request.SupplierProductRequest;
import com.smartgrocery.entity.SupplierProduct;
import com.smartgrocery.entity.SupplierPayment;
import com.smartgrocery.entity.User;
import com.smartgrocery.enums.SupplierProductStatus;
import com.smartgrocery.repository.SupplierPaymentRepository;
import com.smartgrocery.repository.SupplierProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierProductRepository supplierProductRepository;
    private final SupplierPaymentRepository supplierPaymentRepository;

    @Transactional
    public SupplierProduct submitProduct(User supplier, SupplierProductRequest request, MultipartFile image) {
        String pictureUrl = null;
        if (image != null && !image.isEmpty()) {
            pictureUrl = saveImage(image);
        }

        SupplierProduct product = SupplierProduct.builder()
                .supplier(supplier)
                .name(request.getName())
                .description(request.getDescription())
                .pictureUrl(pictureUrl)
                .quantity(request.getQuantity())
                .expiryDate(request.getExpiryDate())
                .transportMode(request.getTransportMode())
                .vehicleType(request.getVehicleType())
                .location(request.getLocation())
                .pricePerUnit(request.getPricePerUnit())
                .vehicleNumber(request.getVehicleNumber())
                .status(SupplierProductStatus.PENDING)
                .build();

        return supplierProductRepository.save(product);
    }

    @Transactional
    public void uploadProductImage(Long productId, MultipartFile image) {
        SupplierProduct product = supplierProductRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        String pictureUrl = saveImage(image);
        product.setPictureUrl(pictureUrl);
        supplierProductRepository.save(product);
    }

    public List<SupplierProduct> getMySubmissions(Long supplierId) {
        return supplierProductRepository.findBySupplierIdOrderBySubmittedAtDesc(supplierId);
    }

    public List<SupplierPayment> getMyPayments(Long supplierId) {
        return supplierPaymentRepository.findBySupplierId(supplierId);
    }

    public SupplierPayment getPaymentById(Long id) {
        return supplierPaymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    private String saveImage(MultipartFile image) {
        try {
            String uploadDir = "uploads/images";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(image.getInputStream(), filePath);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }
}
