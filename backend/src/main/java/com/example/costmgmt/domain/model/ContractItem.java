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
@Table(name = "contract_item")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractItem extends BaseEntity {
  private UUID contractId;
  private UUID refBoqItemId;
  private String itemCode;
  private String itemName;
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
