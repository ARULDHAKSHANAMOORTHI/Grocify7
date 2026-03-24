package com.smartgrocery.repository;

import com.smartgrocery.entity.Delivery;
import com.smartgrocery.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findByDeliveryAgentId(Long agentId);
    List<Delivery> findByDeliveryAgentIdAndStatus(Long agentId, DeliveryStatus status);
}
