package com.tailor.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
	    name = "customers",
	    indexes = {
	        @Index(name = "idx_customer_phone", columnList = "phone"),
	        @Index(name = "idx_customer_name", columnList = "name")
	    }
	)

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String phone;


    private String address;

    private LocalDateTime createdAt;

    // CUSTOMER → ORDERS (One-to-Many)
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<OrderEntity> orders;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
