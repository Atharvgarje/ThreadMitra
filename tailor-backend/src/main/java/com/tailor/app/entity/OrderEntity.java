package com.tailor.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
	    name = "orders",
	    indexes = {
	        @Index(name = "idx_order_status", columnList = "status"),
	        @Index(name = "idx_order_customer", columnList = "customer_id"),
	        @Index(name = "idx_order_worker", columnList = "worker_id"),
	        @Index(name = "idx_order_delivery", columnList = "deliveryDate"),
	        @Index(name = "idx_order_created", columnList = "createdAt")
	    }
	)

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1 customer -> many orders
    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // measurement (optional)
    @ManyToOne
    @JoinColumn(name = "measurement_id")
    private Measurement measurement;

    @Column(nullable = false)
    private String itemType;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Double advance;

    @Column(nullable = false)
    private Double balance;


    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private boolean urgent;

    @ManyToOne
    @JoinColumn(name = "worker_id")
    private Worker assignedWorker;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();

        if (advance == null) advance = 0.0;
        if (price == null) price = 0.0;

        balance = price - advance;

        // DEFAULT STATUS FIXED HERE
        if (status == null) status = OrderStatus.PENDING;
    }
}
