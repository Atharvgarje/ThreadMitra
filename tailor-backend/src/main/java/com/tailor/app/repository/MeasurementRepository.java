package com.tailor.app.repository;

import com.tailor.app.entity.Measurement;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MeasurementRepository extends JpaRepository<Measurement, Long> {

	Optional<Measurement> findByItemTypeIgnoreCase(String itemType);

	boolean existsByItemTypeIgnoreCase(String itemType);
}
