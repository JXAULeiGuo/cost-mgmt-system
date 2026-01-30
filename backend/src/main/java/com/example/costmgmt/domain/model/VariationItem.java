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
@Table(name = "variation_item")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VariationItem extends BaseEntity {
  private UUID variationId;
  private UUID refBoqItemId;
  private UUID refContractItemId;
  private String itemCode;
  private String itemName;
  private String unit;
  private BigDecimal quantityDelta;
  private BigDecimal unitPriceExclTax;
  private BigDecimal amountDeltaExclTax;
  private BigDecimal taxRate;
  private BigDecimal taxAmount;
  private BigDecimal amountDeltaInclTax;
  private String costCode;
  private String remark;
}
