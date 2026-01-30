package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.BoqResourceLine;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoqResourceLineRepository extends JpaRepository<BoqResourceLine, UUID> {
  List<BoqResourceLine> findByBoqItemId(UUID boqItemId);
}
