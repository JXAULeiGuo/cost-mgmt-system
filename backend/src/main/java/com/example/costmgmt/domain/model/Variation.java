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
@Table(name = "variation")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Variation extends BaseEntity {
  private UUID projectId;
  private UUID sectionId;
  private UUID contractId;
  private String variationNo;
  private String title;
  private String reason;
  private String type;
  private String status;
  private BigDecimal amountDeltaExclTax;
  private BigDecimal taxAmount;
  private BigDecimal amountDeltaInclTax;
  private UUID createdBy;
  private OffsetDateTime submittedAt;
  private OffsetDateTime approvedAt;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private String snapshotJson;

  private String snapshotHash;
}
