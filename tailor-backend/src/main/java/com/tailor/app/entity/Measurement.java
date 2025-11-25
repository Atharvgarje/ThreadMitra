package com.tailor.app.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(
	    name = "measurements",
	    indexes = {
	        @Index(name = "idx_measurement_itemType", columnList = "itemType")
	    }
	)

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Measurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // BLOUSE, KURTA, SHIRT, LEHENGA, etc.
    private String itemType;

    // Stores measurement fields as JSON text
    @Column(columnDefinition = "TEXT")
    private String fieldsJson;

    private LocalDateTime createdAt;

    @PrePersist
    public void setCreationTime() {
        createdAt = LocalDateTime.now();
    }
}
