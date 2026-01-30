package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Measurement;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeasurementRepository extends JpaRepository<Measurement, UUID> {}
