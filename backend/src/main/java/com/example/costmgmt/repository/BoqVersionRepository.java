package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.BoqVersion;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoqVersionRepository extends JpaRepository<BoqVersion, UUID> {
  List<BoqVersion> findByProjectIdAndSectionId(UUID projectId, UUID sectionId);
}
