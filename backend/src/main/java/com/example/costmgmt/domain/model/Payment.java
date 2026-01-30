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
@Table(name = "payment")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment extends BaseEntity {
  private UUID projectId;
  private UUID contractId;
  private UUID paymentApplicationId;
  private LocalDate payDate;
  private String payee;
  private String bankAccountMasked;
  private BigDecimal amountInclTax;
  private UUID voucherFileId;
  private String remark;
}
