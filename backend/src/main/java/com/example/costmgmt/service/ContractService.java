package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.Contract;
import com.example.costmgmt.domain.model.ContractItem;
import com.example.costmgmt.dto.ContractCreateRequest;
import com.example.costmgmt.dto.ContractItemCreateRequest;
import com.example.costmgmt.repository.ContractItemRepository;
import com.example.costmgmt.repository.ContractRepository;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContractService {
  private final ContractRepository contractRepository;
  private final ContractItemRepository contractItemRepository;

  public ContractService(ContractRepository contractRepository,
                         ContractItemRepository contractItemRepository) {
    this.contractRepository = contractRepository;
    this.contractItemRepository = contractItemRepository;
  }

  @Transactional
  public Contract createContract(ContractCreateRequest request, UUID createdBy) {
    Contract contract = Contract.builder()
        .projectId(request.projectId())
        .sectionId(request.sectionId())
        .contractNo(request.contractNo())
        .name(request.name())
        .partyA(request.partyA())
        .partyB(request.partyB())
        .pricingMode(request.pricingMode() == null ? "UNIT_PRICE" : request.pricingMode())
        .taxIncluded(request.taxIncluded() == null ? Boolean.TRUE : request.taxIncluded())
        .taxRate(DecimalUtils.defaultZero(request.taxRate()))
        .amountExclTax(BigDecimal.ZERO)
        .taxAmount(BigDecimal.ZERO)
        .amountInclTax(BigDecimal.ZERO)
        .signDate(request.signDate())
        .startDate(request.startDate())
        .endDate(request.endDate())
        .status("DRAFT")
        .remark(request.remark())
        .createdBy(createdBy)
        .build();
    return contractRepository.save(contract);
  }

  public Page<Contract> listContracts(UUID projectId, UUID sectionId, String keyword,
                                      int page, int pageSize) {
    Pageable pageable = PageRequest.of(page - 1, pageSize);
    return contractRepository.search(projectId, sectionId, keyword, pageable);
  }

  @Transactional
  public List<ContractItem> createItems(UUID contractId, List<ContractItemCreateRequest> items) {
    Contract contract = contractRepository.findById(contractId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "contract not found"));
    if (!"DRAFT".equals(contract.getStatus())) {
      throw new BusinessException(ErrorCode.CONFLICT, "contract not editable");
    }
    if (items == null || items.isEmpty()) {
      return List.of();
    }

    List<String> itemCodes = items.stream()
        .map(ContractItemCreateRequest::itemCode)
        .distinct()
        .toList();
    Map<String, ContractItem> existing = contractItemRepository
        .findByContractIdAndItemCodeIn(contractId, itemCodes)
        .stream()
        .collect(Collectors.toMap(ContractItem::getItemCode, Function.identity(), (a, b) -> a));
    Map<String, ContractItem> toSave = new LinkedHashMap<>();
    for (ContractItemCreateRequest item : items) {
      BigDecimal amountExcl = DecimalUtils.multiply(item.quantity(), item.unitPriceExclTax(), 2);
      BigDecimal tax = amountExcl.multiply(item.taxRate())
          .setScale(2, java.math.RoundingMode.HALF_UP);
      ContractItem entity = existing.get(item.itemCode());
      if (entity == null) {
        entity = ContractItem.builder()
            .contractId(contractId)
            .itemCode(item.itemCode())
            .build();
      }
      entity.setRefBoqItemId(item.refBoqItemId());
      entity.setItemName(item.itemName());
      entity.setUnit(item.unit());
      entity.setQuantity(item.quantity());
      entity.setUnitPriceExclTax(item.unitPriceExclTax());
      entity.setAmountExclTax(amountExcl);
      entity.setTaxRate(item.taxRate());
      entity.setTaxAmount(tax);
      entity.setAmountInclTax(amountExcl.add(tax));
      entity.setCostCode(item.costCode());
      entity.setRemark(item.remark());
      toSave.put(item.itemCode(), entity);
    }
    List<ContractItem> saved = contractItemRepository.saveAll(new ArrayList<>(toSave.values()));

    recalcContractTotals(contractId);
    return saved;
  }

  private void recalcContractTotals(UUID contractId) {
    List<ContractItem> items = contractItemRepository.findByContractId(contractId);
    BigDecimal totalExcl = BigDecimal.ZERO;
    BigDecimal totalTax = BigDecimal.ZERO;
    BigDecimal totalIncl = BigDecimal.ZERO;
    for (ContractItem item : items) {
      totalExcl = DecimalUtils.add(totalExcl, item.getAmountExclTax());
      totalTax = DecimalUtils.add(totalTax, item.getTaxAmount());
      totalIncl = DecimalUtils.add(totalIncl, item.getAmountInclTax());
    }
    Contract contract = contractRepository.findById(contractId).orElse(null);
    if (contract != null) {
      contract.setAmountExclTax(totalExcl);
      contract.setTaxAmount(totalTax);
      contract.setAmountInclTax(totalIncl);
      contractRepository.save(contract);
    }
  }
}
