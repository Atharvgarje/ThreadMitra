package com.tailor.app.repository;

import com.tailor.app.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByOrder_Id(Long orderId);
    Optional<Bill> findTopByOrderByIdDesc();
}
