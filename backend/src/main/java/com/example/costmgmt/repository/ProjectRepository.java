package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Project;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
  @Query("select p from Project p where p.orgId = :orgId and (:keyword is null or "
      + "lower(p.name) like lower(concat('%', :keyword, '%')) or "
      + "lower(p.code) like lower(concat('%', :keyword, '%')))")
  Page<Project> search(@Param("orgId") UUID orgId, @Param("keyword") String keyword, Pageable pageable);
}
