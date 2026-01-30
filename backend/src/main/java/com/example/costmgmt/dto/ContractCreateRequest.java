package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID sectionId,
    @NotBlank String contractNo,
    @NotBlank String name,
    String partyA,
    String partyB,
    String pricingMode,
    Boolean taxIncluded,
    BigDecimal taxRate,
    LocalDate signDate,
    LocalDate startDate,
    LocalDate endDate,
    String remark
) {}
