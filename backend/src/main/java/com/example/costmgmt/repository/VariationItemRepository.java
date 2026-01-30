package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.VariationItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariationItemRepository extends JpaRepository<VariationItem, UUID> {
  List<VariationItem> findByVariationId(UUID variationId);
}
