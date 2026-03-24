package com.smartgrocery.service;

import com.smartgrocery.entity.Delivery;
import com.smartgrocery.entity.Order;
import com.smartgrocery.enums.DeliveryStatus;
import com.smartgrocery.enums.OrderStatus;
import com.smartgrocery.repository.DeliveryRepository;
import com.smartgrocery.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final OrderRepository orderRepository;

    public List<Delivery> getMyAssignments(Long agentId) {
        return deliveryRepository.findByDeliveryAgentId(agentId);
    }

    @Transactional
    public Delivery markDelivered(Long deliveryId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        // Enforce: only allow delivery after inventory manager has loaded the order
        if (delivery.getOrder().getStatus() != OrderStatus.OUT_FOR_DELIVERY) {
            throw new RuntimeException(
                    "Cannot mark as delivered. Order must be loaded by inventory manager first. Current status: "
                            + delivery.getOrder().getStatus());
        }

        delivery.setStatus(DeliveryStatus.DELIVERED);
        delivery.setDeliveredAt(LocalDateTime.now());

        Order order = delivery.getOrder();
        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        return deliveryRepository.save(delivery);
    }
}
