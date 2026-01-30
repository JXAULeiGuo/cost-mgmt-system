package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PriceItemCreateRequest(
    @NotNull UUID resourceId,
    @NotNull BigDecimal unitPriceExclTax,
    @NotNull BigDecimal taxRate
) {}
