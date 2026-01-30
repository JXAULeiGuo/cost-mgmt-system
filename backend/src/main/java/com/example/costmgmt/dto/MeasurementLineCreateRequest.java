package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record MeasurementLineCreateRequest(
    UUID refContractItemId,
    UUID refBoqItemId,
    String itemCode,
    String itemName,
    String unit,
    @NotNull BigDecimal qtyPeriod,
    @NotNull BigDecimal unitPriceExclTax,
    @NotNull BigDecimal taxRate,
    String remark
) {}
