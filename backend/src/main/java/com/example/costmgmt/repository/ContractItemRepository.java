package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.ContractItem;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractItemRepository extends JpaRepository<ContractItem, UUID> {
  List<ContractItem> findByContractId(UUID contractId);

  Optional<ContractItem> findByContractIdAndItemCode(UUID contractId, String itemCode);

  List<ContractItem> findByContractIdAndItemCodeIn(UUID contractId, Collection<String> itemCodes);
}
