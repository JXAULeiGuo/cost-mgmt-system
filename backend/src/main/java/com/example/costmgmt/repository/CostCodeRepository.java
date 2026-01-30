package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.CostCode;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CostCodeRepository extends JpaRepository<CostCode, UUID> {
  List<CostCode> findByOrgId(UUID orgId);
}
