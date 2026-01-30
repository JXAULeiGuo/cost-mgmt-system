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
@Table(name = "boq_resource_line")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoqResourceLine extends BaseEntity {
  private UUID boqItemId;
  private UUID resourceId;
  private BigDecimal consumeQty;
  private BigDecimal unitPriceExclTax;
  private BigDecimal amountExclTax;
  private String priceSource;
  private UUID priceRefId;
  private String remark;
}
