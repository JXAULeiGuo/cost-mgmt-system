package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "invoice")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Invoice extends BaseEntity {
  private UUID projectId;
  private UUID contractId;
  private String invoiceNo;
  private LocalDate invoiceDate;
  private BigDecimal amountExclTax;
  private BigDecimal taxAmount;
  private BigDecimal amountInclTax;
  private UUID fileId;
  private String remark;
}
