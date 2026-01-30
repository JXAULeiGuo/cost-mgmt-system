package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record VariationItemCreateRequest(
    UUID refBoqItemId,
    UUID refContractItemId,
    String itemCode,
    String itemName,
    String unit,
    @NotNull BigDecimal quantityDelta,
    @NotNull BigDecimal unitPriceExclTax,
    @NotNull BigDecimal taxRate,
    String costCode,
    String remark
) {}
