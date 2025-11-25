package com.tailor.app.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
	    name = "workers",
	    indexes = {
	        @Index(name = "idx_worker_name", columnList = "name"),
	        @Index(name = "idx_worker_role", columnList = "role")
	    }
	)

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String phone;

    // CUTTING, STITCHING, BOTH
    private String role;
}
