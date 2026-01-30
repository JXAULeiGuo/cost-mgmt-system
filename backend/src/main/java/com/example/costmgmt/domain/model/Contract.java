package com.example.costmgmt.domain.model;

import jakarta.persistence.Column;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "contract")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contract extends BaseEntity {
  private UUID projectId;
  private UUID sectionId;
  private String contractNo;
  private String name;
  private String partyA;
  private String partyB;
  private String pricingMode;
  private Boolean taxIncluded;
  private BigDecimal taxRate;
  private BigDecimal amountExclTax;
  private BigDecimal taxAmount;
  private BigDecimal amountInclTax;
  private LocalDate signDate;
  private LocalDate startDate;
  private LocalDate endDate;
  private String status;
  private String remark;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb")
  private String snapshotJson;

  private String snapshotHash;
  private UUID createdBy;
}
