package com.smartgrocery.repository;

import com.smartgrocery.entity.Product;
import com.smartgrocery.enums.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
    List<Product> findByActiveTrueAndCurrentStockGreaterThan(int stock);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.currentStock <= :threshold")
    List<Product> findLowStockProducts(int threshold);

    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% AND p.active = true")
    List<Product> searchByName(String keyword);

    List<Product> findByActiveTrueAndCategory(ProductCategory category);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.category = :category AND p.name LIKE %:keyword%")
    List<Product> searchByNameAndCategory(String keyword, ProductCategory category);

    @Modifying
    @Query("UPDATE Product p SET p.category = com.smartgrocery.enums.ProductCategory.OTHER WHERE p.category IS NULL")
    int fixNullCategories();
}
