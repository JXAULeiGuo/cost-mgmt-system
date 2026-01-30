package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.PriceItem;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceItemRepository extends JpaRepository<PriceItem, UUID> {
  Optional<PriceItem> findByPriceBookIdAndResourceId(UUID priceBookId, UUID resourceId);

  List<PriceItem> findByPriceBookIdAndResourceIdIn(UUID priceBookId, Collection<UUID> resourceIds);
}
