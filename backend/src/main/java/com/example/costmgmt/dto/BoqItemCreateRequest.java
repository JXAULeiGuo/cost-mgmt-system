package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record BoqItemCreateRequest(
    UUID parentId,
    @NotBlank String itemCode,
    @NotBlank String itemName,
    @NotBlank String unit,
    @NotNull BigDecimal quantity,
    String costCode,
    BigDecimal taxRate,
    String remark
) {}
