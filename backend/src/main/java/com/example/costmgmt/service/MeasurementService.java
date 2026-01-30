package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.ContractItem;
import com.example.costmgmt.domain.model.Measurement;
import com.example.costmgmt.domain.model.MeasurementLine;
import com.example.costmgmt.dto.MeasurementCreateRequest;
import com.example.costmgmt.dto.MeasurementLineCreateRequest;
import com.example.costmgmt.repository.ContractItemRepository;
import com.example.costmgmt.repository.MeasurementLineRepository;
import com.example.costmgmt.repository.MeasurementRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MeasurementService {
  private final MeasurementRepository measurementRepository;
  private final MeasurementLineRepository lineRepository;
  private final ContractItemRepository contractItemRepository;

  public MeasurementService(MeasurementRepository measurementRepository,
                            MeasurementLineRepository lineRepository,
                            ContractItemRepository contractItemRepository) {
    this.measurementRepository = measurementRepository;
    this.lineRepository = lineRepository;
    this.contractItemRepository = contractItemRepository;
  }

  @Transactional
  public Measurement createMeasurement(MeasurementCreateRequest request, UUID createdBy) {
    Measurement measurement = Measurement.builder()
        .projectId(request.projectId())
        .sectionId(request.sectionId())
        .contractId(request.contractId())
        .periodNo(request.periodNo())
        .startDate(request.startDate())
        .endDate(request.endDate())
        .status("DRAFT")
        .amountPeriodExclTax(BigDecimal.ZERO)
        .taxAmount(BigDecimal.ZERO)
        .amountPeriodInclTax(BigDecimal.ZERO)
        .amountCumExclTax(BigDecimal.ZERO)
        .amountCumInclTax(BigDecimal.ZERO)
        .payableInclTax(BigDecimal.ZERO)
        .createdBy(createdBy)
        .build();
    return measurementRepository.save(measurement);
  }

  @Transactional
  public MeasurementLine addLine(UUID measurementId, MeasurementLineCreateRequest request) {
    Measurement measurement = measurementRepository.findById(measurementId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "measurement not found"));
    if (!"DRAFT".equals(measurement.getStatus())) {
      throw new BusinessException(ErrorCode.CONFLICT, "measurement not editable");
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

    BigDecimal amountExcl = DecimalUtils.multiply(request.qtyPeriod(),
        request.unitPriceExclTax(), 2);
    BigDecimal tax = amountExcl.multiply(request.taxRate())
        .setScale(2, java.math.RoundingMode.HALF_UP);
    MeasurementLine line = MeasurementLine.builder()
        .measurementId(measurementId)
        .refContractItemId(request.refContractItemId())
        .refBoqItemId(refBoqItemId)
        .itemCode(itemCode)
        .itemName(itemName)
        .unit(unit)
        .qtyPeriod(request.qtyPeriod())
        .qtyCum(request.qtyPeriod())
        .unitPriceExclTax(request.unitPriceExclTax())
        .amountPeriodExclTax(amountExcl)
        .taxRate(request.taxRate())
        .taxAmount(tax)
        .amountPeriodInclTax(amountExcl.add(tax))
        .remark(request.remark())
        .build();
    MeasurementLine saved = lineRepository.save(line);
    recalcTotals(measurementId);
    return saved;
  }

  @Transactional
  public Measurement recalcTotals(UUID measurementId) {
    Measurement measurement = measurementRepository.findById(measurementId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "measurement not found"));
    if (!"DRAFT".equals(measurement.getStatus())) {
      throw new BusinessException(ErrorCode.CONFLICT, "measurement not editable");
    }
    List<MeasurementLine> lines = lineRepository.findByMeasurementId(measurementId);
    BigDecimal totalExcl = BigDecimal.ZERO;
    BigDecimal totalTax = BigDecimal.ZERO;
    BigDecimal totalIncl = BigDecimal.ZERO;
    for (MeasurementLine line : lines) {
      totalExcl = DecimalUtils.add(totalExcl, line.getAmountPeriodExclTax());
      totalTax = DecimalUtils.add(totalTax, line.getTaxAmount());
      totalIncl = DecimalUtils.add(totalIncl, line.getAmountPeriodInclTax());
    }
    measurement.setAmountPeriodExclTax(totalExcl);
    measurement.setTaxAmount(totalTax);
    measurement.setAmountPeriodInclTax(totalIncl);
    measurement.setAmountCumExclTax(totalExcl);
    measurement.setAmountCumInclTax(totalIncl);
    measurement.setPayableInclTax(totalIncl);
    return measurementRepository.save(measurement);
  }

  private boolean isBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  private String firstNonBlank(String value, String fallback) {
    return isBlank(value) ? fallback : value;
  }
}
