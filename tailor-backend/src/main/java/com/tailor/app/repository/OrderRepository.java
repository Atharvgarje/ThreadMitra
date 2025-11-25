package com.tailor.app.repository;

import com.tailor.app.entity.OrderEntity;
import com.tailor.app.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByStatus(OrderStatus status);

    List<OrderEntity> findByDeliveryDate(LocalDate date);

    List<OrderEntity> findByUrgentTrue();
    
}
