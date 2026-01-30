package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record ContractItemCreateRequest(
    UUID refBoqItemId,
    @NotBlank String itemCode,
    @NotBlank String itemName,
    @NotBlank String unit,
    @NotNull BigDecimal quantity,
    @NotNull BigDecimal unitPriceExclTax,
    @NotNull BigDecimal taxRate,
    String costCode,
    String remark
) {}
