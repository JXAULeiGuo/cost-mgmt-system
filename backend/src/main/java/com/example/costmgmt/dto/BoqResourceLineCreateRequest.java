package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record BoqResourceLineCreateRequest(
    @NotNull UUID resourceId,
    @NotNull BigDecimal consumeQty,
    String priceSource,
    UUID priceRefId,
    BigDecimal unitPriceExclTax,
    String remark
) {}
