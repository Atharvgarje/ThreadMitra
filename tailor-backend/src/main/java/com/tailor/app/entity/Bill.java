package com.tailor.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
	    name = "bills",
	    uniqueConstraints = @UniqueConstraint(columnNames = {"order_id"}),
	    indexes = {
	        @Index(name = "idx_bill_order", columnList = "order_id"),
	        @Index(name = "idx_bill_number", columnList = "billNumber")
	    }
	)

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One order has one bill. Simple.
    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private OrderEntity order;

    private String billNumber; // e.g. BILL-2025-0001

    private Double totalAmount;

    private Double advance;

    private Double balance;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
