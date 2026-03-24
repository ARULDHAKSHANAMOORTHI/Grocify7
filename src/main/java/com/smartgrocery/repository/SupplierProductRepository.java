package com.smartgrocery.repository;

import com.smartgrocery.entity.SupplierProduct;
import com.smartgrocery.enums.SupplierProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {
    List<SupplierProduct> findBySupplierId(Long supplierId);
    List<SupplierProduct> findByStatus(SupplierProductStatus status);
    List<SupplierProduct> findBySupplierIdOrderBySubmittedAtDesc(Long supplierId);
}
