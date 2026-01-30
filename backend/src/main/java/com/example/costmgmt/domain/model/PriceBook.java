package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "price_book")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceBook extends BaseEntity {
  private UUID orgId;
  private String region;
  private String priceMonth;
  private String source;
  private String currency;
}
