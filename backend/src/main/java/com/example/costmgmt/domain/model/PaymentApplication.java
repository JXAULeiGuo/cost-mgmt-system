package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payment_application")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentApplication extends BaseEntity {
  private UUID projectId;
  private UUID sectionId;
  private UUID contractId;
  private UUID measurementId;
  private String applyNo;
  private String status;
  private BigDecimal amountApplyInclTax;
  private String remark;
  private UUID createdBy;
  private OffsetDateTime submittedAt;
  private OffsetDateTime approvedAt;
}
