package com.tailor.app.scheduler;

import com.tailor.app.entity.OrderEntity;
import com.tailor.app.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final OrderRepository orderRepository;

    // Runs every day at 8:00 AM
    @Scheduled(cron = "0 0 8 * * *")
    public void dailyReminders() {

        LocalDate today = LocalDate.now();

        List<OrderEntity> dueToday = orderRepository.findByDeliveryDate(today);
        for (OrderEntity o : dueToday) {
            System.out.println("[REMINDER] Order " + o.getId() + " for " 
                    + o.getCustomer().getName() + " is due today.");
        }

        List<OrderEntity> urgent = orderRepository.findByUrgentTrue();
        for (OrderEntity o : urgent) {
            System.out.println("[URGENT] Order " + o.getId() + " is marked urgent for "
                    + o.getCustomer().getName());
        }
    }
}
