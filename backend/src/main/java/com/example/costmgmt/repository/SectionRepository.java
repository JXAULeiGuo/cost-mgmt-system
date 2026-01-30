package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Section;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, UUID> {
  List<Section> findByProjectId(UUID projectId);
}
