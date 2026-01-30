package com.example.costmgmt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DecimalUtils {
  private DecimalUtils() {}

  public static BigDecimal defaultZero(BigDecimal value) {
    return value == null ? BigDecimal.ZERO : value;
  }

  public static BigDecimal multiply(BigDecimal a, BigDecimal b, int scale) {
    if (a == null || b == null) {
      return BigDecimal.ZERO.setScale(scale, RoundingMode.HALF_UP);
    }
    return a.multiply(b).setScale(scale, RoundingMode.HALF_UP);
  }

  public static BigDecimal add(BigDecimal a, BigDecimal b) {
    return defaultZero(a).add(defaultZero(b));
  }
}
