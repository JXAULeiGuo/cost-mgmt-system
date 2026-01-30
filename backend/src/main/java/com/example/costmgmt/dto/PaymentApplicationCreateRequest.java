package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PaymentApplicationCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID sectionId,
    @NotNull UUID contractId,
    UUID measurementId,
    @NotBlank String applyNo,
    @NotNull BigDecimal amountApplyInclTax,
    String remark
) {}
