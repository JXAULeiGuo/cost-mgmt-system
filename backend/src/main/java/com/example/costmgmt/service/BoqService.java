package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.BoqItem;
import com.example.costmgmt.domain.model.BoqResourceLine;
import com.example.costmgmt.domain.model.BoqVersion;
import com.example.costmgmt.dto.BoqCompareDTO;
import com.example.costmgmt.dto.BoqItemCreateRequest;
import com.example.costmgmt.dto.BoqResourceLineCreateRequest;
import com.example.costmgmt.dto.BoqVersionCreateRequest;
import com.example.costmgmt.repository.BoqItemRepository;
import com.example.costmgmt.repository.BoqResourceLineRepository;
import com.example.costmgmt.repository.BoqVersionRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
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
public class BoqService {
  private final BoqVersionRepository versionRepository;
  private final BoqItemRepository itemRepository;
  private final BoqResourceLineRepository lineRepository;

  public BoqService(BoqVersionRepository versionRepository,
                    BoqItemRepository itemRepository,
                    BoqResourceLineRepository lineRepository) {
    this.versionRepository = versionRepository;
    this.itemRepository = itemRepository;
    this.lineRepository = lineRepository;
  }

  @Transactional
  public BoqVersion createVersion(BoqVersionCreateRequest request, UUID createdBy) {
    BoqVersion version = BoqVersion.builder()
        .projectId(request.projectId())
        .sectionId(request.sectionId())
        .versionNo(request.versionNo())
        .name(request.name())
        .status("DRAFT")
        .feeRuleId(request.feeRuleId())
        .taxRuleId(request.taxRuleId())
        .currency("CNY")
        .totalExclTax(BigDecimal.ZERO)
        .taxAmount(BigDecimal.ZERO)
        .totalInclTax(BigDecimal.ZERO)
        .createdBy(createdBy)
        .build();
    return versionRepository.save(version);
  }

  public List<BoqVersion> listVersions(UUID projectId, UUID sectionId) {
    return versionRepository.findByProjectIdAndSectionId(projectId, sectionId);
  }

  public Page<BoqItem> listItems(UUID versionId, String keyword, int page, int pageSize) {
    Pageable pageable = PageRequest.of(page - 1, pageSize);
    return itemRepository.search(versionId, keyword, pageable);
  }

  @Transactional
  public BoqItem createItem(UUID versionId, BoqItemCreateRequest request) {
    BoqVersion version = getVersion(versionId);
    ensureDraft(version.getStatus());

    BigDecimal taxRate = DecimalUtils.defaultZero(request.taxRate());
    BoqItem item = BoqItem.builder()
        .boqVersionId(versionId)
        .parentId(request.parentId())
        .itemCode(request.itemCode())
        .itemName(request.itemName())
        .itemType("BOQ")
        .unit(request.unit())
        .quantity(request.quantity())
        .unitPriceExclTax(BigDecimal.ZERO)
        .amountExclTax(BigDecimal.ZERO)
        .taxRate(taxRate)
        .taxAmount(BigDecimal.ZERO)
        .amountInclTax(BigDecimal.ZERO)
        .costCode(request.costCode())
        .remark(request.remark())
        .build();
    return itemRepository.save(item);
  }

  @Transactional
  public BoqItem updateItem(UUID itemId, BoqItemCreateRequest request) {
    BoqItem item = itemRepository.findById(itemId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq item not found"));
    BoqVersion version = getVersion(item.getBoqVersionId());
    ensureDraft(version.getStatus());

    item.setParentId(request.parentId());
    item.setItemCode(request.itemCode());
    item.setItemName(request.itemName());
    item.setUnit(request.unit());
    item.setQuantity(request.quantity());
    item.setCostCode(request.costCode());
    item.setRemark(request.remark());
    if (request.taxRate() != null) {
      item.setTaxRate(request.taxRate());
    }
    recalcItemAmounts(item);
    return itemRepository.save(item);
  }

  @Transactional
  public BoqResourceLine addResourceLine(UUID itemId, BoqResourceLineCreateRequest request) {
    BoqItem item = itemRepository.findById(itemId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq item not found"));
    BoqVersion version = getVersion(item.getBoqVersionId());
    ensureDraft(version.getStatus());

    BigDecimal unitPrice = DecimalUtils.defaultZero(request.unitPriceExclTax());
    BigDecimal amount = DecimalUtils.multiply(request.consumeQty(), unitPrice, 2);
    String priceSource = request.priceSource();
    if (priceSource == null || priceSource.trim().isEmpty()) {
      priceSource = "MANUAL";
    }
    BoqResourceLine line = BoqResourceLine.builder()
        .boqItemId(itemId)
        .resourceId(request.resourceId())
        .consumeQty(request.consumeQty())
        .unitPriceExclTax(unitPrice)
        .amountExclTax(amount)
        .priceSource(priceSource)
        .priceRefId(request.priceRefId())
        .remark(request.remark())
        .build();
    BoqResourceLine saved = lineRepository.save(line);

    recalcItemFromLines(itemId);
    return saved;
  }

  @Transactional
  public BoqVersion recalcVersion(UUID versionId) {
    BoqVersion version = getVersion(versionId);
    ensureDraft(version.getStatus());
    List<BoqItem> items = itemRepository.findByBoqVersionId(versionId);
    BigDecimal totalExcl = BigDecimal.ZERO;
    BigDecimal totalTax = BigDecimal.ZERO;
    BigDecimal totalIncl = BigDecimal.ZERO;
    for (BoqItem item : items) {
      totalExcl = DecimalUtils.add(totalExcl, item.getAmountExclTax());
      totalTax = DecimalUtils.add(totalTax, item.getTaxAmount());
      totalIncl = DecimalUtils.add(totalIncl, item.getAmountInclTax());
    }
    version.setTotalExclTax(totalExcl);
    version.setTaxAmount(totalTax);
    version.setTotalInclTax(totalIncl);
    return versionRepository.save(version);
  }

  public BoqCompareDTO compare(UUID baseId, UUID targetId) {
    BoqVersion base = getVersion(baseId);
    BoqVersion target = getVersion(targetId);
    BigDecimal deltaExcl = DecimalUtils.defaultZero(target.getTotalExclTax())
        .subtract(DecimalUtils.defaultZero(base.getTotalExclTax()));
    BigDecimal deltaIncl = DecimalUtils.defaultZero(target.getTotalInclTax())
        .subtract(DecimalUtils.defaultZero(base.getTotalInclTax()));

    List<BoqItem> baseItems = itemRepository.findByBoqVersionId(baseId);
    List<BoqItem> targetItems = itemRepository.findByBoqVersionId(targetId);
    Map<String, BoqItem> baseMap = baseItems.stream()
        .collect(Collectors.toMap(BoqItem::getItemCode, Function.identity(), (a, b) -> a));

    List<BoqCompareDTO.BoqCompareItem> changes = new ArrayList<>();
    for (BoqItem targetItem : targetItems) {
      BoqItem baseItem = baseMap.get(targetItem.getItemCode());
      if (baseItem == null) {
        continue;
      }
      BigDecimal baseIncl = DecimalUtils.defaultZero(baseItem.getAmountInclTax());
      BigDecimal targetIncl = DecimalUtils.defaultZero(targetItem.getAmountInclTax());
      if (baseIncl.compareTo(targetIncl) != 0) {
        changes.add(new BoqCompareDTO.BoqCompareItem(
            targetItem.getItemCode(),
            "amountInclTax",
            baseIncl,
            targetIncl,
            targetIncl.subtract(baseIncl)));
      }
    }

    return new BoqCompareDTO(
        new BoqCompareDTO.BoqCompareSummary(deltaExcl, deltaIncl),
        changes);
  }

  private BoqVersion getVersion(UUID versionId) {
    return versionRepository.findById(versionId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq version not found"));
  }

  private void ensureDraft(String status) {
    if (!"DRAFT".equals(status)) {
      throw new BusinessException(ErrorCode.CONFLICT, "version not editable");
    }
  }

  private void recalcItemFromLines(UUID itemId) {
    BoqItem item = itemRepository.findById(itemId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq item not found"));
    List<BoqResourceLine> lines = lineRepository.findByBoqItemId(itemId);
    BigDecimal sum = BigDecimal.ZERO;
    for (BoqResourceLine line : lines) {
      sum = DecimalUtils.add(sum, line.getAmountExclTax());
    }
    item.setAmountExclTax(sum);
    BigDecimal taxRate = DecimalUtils.defaultZero(item.getTaxRate());
    BigDecimal tax = sum.multiply(taxRate).setScale(2, java.math.RoundingMode.HALF_UP);
    item.setTaxAmount(tax);
    item.setAmountInclTax(sum.add(tax));
    if (item.getQuantity() != null && item.getQuantity().compareTo(BigDecimal.ZERO) > 0) {
      item.setUnitPriceExclTax(sum.divide(item.getQuantity(), 4, java.math.RoundingMode.HALF_UP));
    }
    itemRepository.save(item);
  }

  private void recalcItemAmounts(BoqItem item) {
    BigDecimal amountExcl = DecimalUtils.multiply(item.getQuantity(),
        DecimalUtils.defaultZero(item.getUnitPriceExclTax()), 2);
    item.setAmountExclTax(amountExcl);
    BigDecimal taxRate = DecimalUtils.defaultZero(item.getTaxRate());
    BigDecimal tax = amountExcl.multiply(taxRate).setScale(2, java.math.RoundingMode.HALF_UP);
    item.setTaxAmount(tax);
    item.setAmountInclTax(amountExcl.add(tax));
  }
}
