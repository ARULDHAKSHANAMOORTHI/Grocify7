package com.smartgrocery.repository;

import com.smartgrocery.entity.Order;
import com.smartgrocery.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    List<Order> findByCustomerIdOrderByPlacedAtDesc(Long customerId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByDeliveryAgentIdAndStatus(Long agentId, OrderStatus status);
    List<Order> findByDeliveryAgentId(Long agentId);
    List<Order> findAllByOrderByPlacedAtDesc();
}
