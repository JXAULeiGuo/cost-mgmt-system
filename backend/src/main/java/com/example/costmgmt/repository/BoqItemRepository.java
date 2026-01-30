package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.BoqItem;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BoqItemRepository extends JpaRepository<BoqItem, UUID> {
  Page<BoqItem> findByBoqVersionId(UUID boqVersionId, Pageable pageable);
  @Query("select b from BoqItem b where b.boqVersionId = :versionId "
      + "and (:keyword is null or lower(b.itemCode) like lower(concat('%', :keyword, '%')) "
      + "or lower(b.itemName) like lower(concat('%', :keyword, '%')))")
  Page<BoqItem> search(@Param("versionId") UUID versionId,
                       @Param("keyword") String keyword,
                       Pageable pageable);
  List<BoqItem> findByBoqVersionId(UUID boqVersionId);
  Optional<BoqItem> findByBoqVersionIdAndItemCode(UUID boqVersionId, String itemCode);
}
