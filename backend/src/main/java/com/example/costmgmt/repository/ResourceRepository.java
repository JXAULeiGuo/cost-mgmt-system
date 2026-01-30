package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Resource;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResourceRepository extends JpaRepository<Resource, UUID> {
  @Query("select r from Resource r where r.orgId = :orgId "
      + "and (:type is null or r.type = :type) "
      + "and (:keyword is null or lower(r.name) like lower(concat('%', :keyword, '%')) "
      + "or lower(r.code) like lower(concat('%', :keyword, '%')))")
  Page<Resource> search(@Param("orgId") UUID orgId,
                        @Param("type") String type,
                        @Param("keyword") String keyword,
                        Pageable pageable);
}
