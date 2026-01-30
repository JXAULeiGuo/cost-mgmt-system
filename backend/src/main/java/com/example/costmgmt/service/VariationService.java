package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.ContractItem;
import com.example.costmgmt.domain.model.Variation;
import com.example.costmgmt.domain.model.VariationItem;
import com.example.costmgmt.dto.VariationCreateRequest;
import com.example.costmgmt.dto.VariationItemCreateRequest;
import com.example.costmgmt.repository.ContractItemRepository;
import com.example.costmgmt.repository.VariationItemRepository;
import com.example.costmgmt.repository.VariationRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VariationService {
  private final VariationRepository variationRepository;
  private final VariationItemRepository itemRepository;
  private final ContractItemRepository contractItemRepository;

  public VariationService(VariationRepository variationRepository,
                          VariationItemRepository itemRepository,
                          ContractItemRepository contractItemRepository) {
    this.variationRepository = variationRepository;
    this.itemRepository = itemRepository;
    this.contractItemRepository = contractItemRepository;
  }

  @Transactional
  public Variation createVariation(VariationCreateRequest request, UUID createdBy) {
    Variation variation = Variation.builder()
        .projectId(request.projectId())
        .sectionId(request.sectionId())
        .contractId(request.contractId())
        .variationNo(request.variationNo())
        .title(request.title())
        .reason(request.reason())
        .type(request.type() == null ? "OTHERS" : request.type())
        .status("DRAFT")
        .amountDeltaExclTax(BigDecimal.ZERO)
        .taxAmount(BigDecimal.ZERO)
        .amountDeltaInclTax(BigDecimal.ZERO)
        .createdBy(createdBy)
        .build();
    return variationRepository.save(variation);
  }

  @Transactional
  public VariationItem addItem(UUID variationId, VariationItemCreateRequest request) {
    Variation variation = variationRepository.findById(variationId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "variation not found"));
    if (!"DRAFT".equals(variation.getStatus())) {
      throw new BusinessException(ErrorCode.CONFLICT, "variation not editable");
    }
    ContractItem contractItem = null;
    if (request.refContractItemId() != null) {
      contractItem = contractItemRepository.findById(request.refContractItemId())
          .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "contract item not found"));
    }

    String itemCode = firstNonBlank(contractItem == null ? null : contractItem.getItemCode(),
        request.itemCode());
    String itemName = firstNonBlank(contractItem == null ? null : contractItem.getItemName(),
        request.itemName());
    String unit = firstNonBlank(contractItem == null ? null : contractItem.getUnit(),
        request.unit());
    if (isBlank(itemCode) || isBlank(itemName) || isBlank(unit)) {
      throw new BusinessException(ErrorCode.BAD_REQUEST, "item info required");
    }
    UUID refBoqItemId = request.refBoqItemId();
    if (refBoqItemId == null && contractItem != null) {
      refBoqItemId = contractItem.getRefBoqItemId();
    }
    String costCode = request.costCode();
    if (costCode == null && contractItem != null) {
      costCode = contractItem.getCostCode();
    }

    BigDecimal amountExcl = DecimalUtils.multiply(request.quantityDelta(),
        request.unitPriceExclTax(), 2);
    BigDecimal tax = amountExcl.multiply(request.taxRate())
        .setScale(2, java.math.RoundingMode.HALF_UP);
    VariationItem item = VariationItem.builder()
        .variationId(variationId)
        .refBoqItemId(refBoqItemId)
        .refContractItemId(request.refContractItemId())
        .itemCode(itemCode)
        .itemName(itemName)
        .unit(unit)
        .quantityDelta(request.quantityDelta())
        .unitPriceExclTax(request.unitPriceExclTax())
        .amountDeltaExclTax(amountExcl)
        .taxRate(request.taxRate())
        .taxAmount(tax)
        .amountDeltaInclTax(amountExcl.add(tax))
        .costCode(costCode)
        .remark(request.remark())
        .build();
    VariationItem saved = itemRepository.save(item);
    recalcTotals(variationId);
    return saved;
  }

  @Transactional
  public Variation recalcTotals(UUID variationId) {
    Variation variation = variationRepository.findById(variationId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "variation not found"));
    if (!"DRAFT".equals(variation.getStatus())) {
      throw new BusinessException(ErrorCode.CONFLICT, "variation not editable");
    }
    List<VariationItem> items = itemRepository.findByVariationId(variationId);
    BigDecimal totalExcl = BigDecimal.ZERO;
    BigDecimal totalTax = BigDecimal.ZERO;
    BigDecimal totalIncl = BigDecimal.ZERO;
    for (VariationItem item : items) {
      totalExcl = DecimalUtils.add(totalExcl, item.getAmountDeltaExclTax());
      totalTax = DecimalUtils.add(totalTax, item.getTaxAmount());
      totalIncl = DecimalUtils.add(totalIncl, item.getAmountDeltaInclTax());
    }
    variation.setAmountDeltaExclTax(totalExcl);
    variation.setTaxAmount(totalTax);
    variation.setAmountDeltaInclTax(totalIncl);
    return variationRepository.save(variation);
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  private String firstNonBlank(String value, String fallback) {
    return isBlank(value) ? fallback : value;
  }
}
