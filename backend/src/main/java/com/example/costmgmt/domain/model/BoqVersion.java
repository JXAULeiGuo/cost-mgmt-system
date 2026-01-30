package com.example.costmgmt.domain.model;

import jakarta.persistence.Column;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "boq_version")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoqVersion extends BaseEntity {
  private UUID projectId;
  private UUID sectionId;
  private String versionNo;
  private String name;
  private String status;
  private UUID feeRuleId;
  private UUID taxRuleId;
  private String currency;

  private BigDecimal totalExclTax;
  private BigDecimal taxAmount;
  private BigDecimal totalInclTax;

  private OffsetDateTime submittedAt;
  private OffsetDateTime approvedAt;
  private OffsetDateTime lockedAt;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private String snapshotJson;

  private String snapshotHash;
  private UUID snapshotBy;
  private UUID createdBy;
}
