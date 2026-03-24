package com.smartgrocery.repository;

import com.smartgrocery.entity.WarehouseStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface WarehouseStockRepository extends JpaRepository<WarehouseStock, Long> {
    List<WarehouseStock> findByProductId(Long productId);

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.expiryDate <= :date AND ws.expiryDate >= CURRENT_DATE")
    List<WarehouseStock> findExpiringSoon(LocalDate date);

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.quantity <= :threshold")
    List<WarehouseStock> findCriticalStock(int threshold);
}
