package com.example.costmgmt.dto;

import java.math.BigDecimal;
import java.util.List;

public record BoqCompareDTO(BoqCompareSummary summary, List<BoqCompareItem> changedItems) {
  public record BoqCompareSummary(BigDecimal deltaExclTax, BigDecimal deltaInclTax) {}

  public record BoqCompareItem(String itemCode, String field, Object base,
                               Object target, BigDecimal deltaAmountInclTax) {}
}
