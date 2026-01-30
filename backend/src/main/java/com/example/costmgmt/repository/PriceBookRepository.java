package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.PriceBook;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriceBookRepository extends JpaRepository<PriceBook, UUID> {
  Page<PriceBook> findByOrgId(UUID orgId, Pageable pageable);
}
