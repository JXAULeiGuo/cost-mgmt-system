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
@Table(name = "boq_item")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoqItem extends BaseEntity {
  private UUID boqVersionId;
  private UUID parentId;
  private String itemCode;
  private String itemName;
  private String itemType;
  private String unit;
  private BigDecimal quantity;
  private BigDecimal unitPriceExclTax;
  private BigDecimal amountExclTax;
  private BigDecimal taxRate;
  private BigDecimal taxAmount;
  private BigDecimal amountInclTax;
  private String costCode;
  private String remark;
}
