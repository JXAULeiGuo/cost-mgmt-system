package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "measurement_line")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasurementLine extends BaseEntity {
  private UUID measurementId;
  private UUID refContractItemId;
  private UUID refBoqItemId;
  private String itemCode;
  private String itemName;
  private String unit;
  private BigDecimal qtyPeriod;
  private BigDecimal qtyCum;
  private BigDecimal unitPriceExclTax;
  private BigDecimal amountPeriodExclTax;
  private BigDecimal taxRate;
  private BigDecimal taxAmount;
  private BigDecimal amountPeriodInclTax;
  private String remark;
}
