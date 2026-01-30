package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.MeasurementLine;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeasurementLineRepository extends JpaRepository<MeasurementLine, UUID> {
  List<MeasurementLine> findByMeasurementId(UUID measurementId);
}
