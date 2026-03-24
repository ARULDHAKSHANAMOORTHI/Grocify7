package com.smartgrocery.service;

import com.smartgrocery.entity.Product;
import com.smartgrocery.enums.ProductCategory;
import com.smartgrocery.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAllActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllActiveProducts();
        }
        return productRepository.searchByName(keyword);
    }

    public List<Product> searchProducts(String keyword, ProductCategory category) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasCategory = category != null;

        if (!hasKeyword && !hasCategory) {
            return getAllActiveProducts();
        } else if (hasKeyword && hasCategory) {
            return productRepository.searchByNameAndCategory(keyword, category);
        } else if (hasCategory) {
            return productRepository.findByActiveTrueAndCategory(category);
        } else {
            return productRepository.searchByName(keyword);
        }
    }

    public List<ProductCategory> getAllCategories() {
        return Arrays.asList(ProductCategory.values());
    }
}
