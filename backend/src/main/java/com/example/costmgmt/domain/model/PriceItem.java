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
@Table(name = "price_item")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceItem extends BaseEntity {
  private UUID priceBookId;
  private UUID resourceId;
  private BigDecimal unitPriceExclTax;
  private BigDecimal taxRate;
  private BigDecimal unitPriceInclTax;
}
