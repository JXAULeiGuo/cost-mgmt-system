package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Contract;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContractRepository extends JpaRepository<Contract, UUID> {
  @Query("select c from Contract c where "
      + "(:projectId is null or c.projectId = :projectId) "
      + "and (:sectionId is null or c.sectionId = :sectionId) "
      + "and (:keyword is null or lower(c.contractNo) like lower(concat('%', :keyword, '%')) "
      + "or lower(c.name) like lower(concat('%', :keyword, '%')))")
  Page<Contract> search(@Param("projectId") UUID projectId,
                        @Param("sectionId") UUID sectionId,
                        @Param("keyword") String keyword,
                        Pageable pageable);
}
