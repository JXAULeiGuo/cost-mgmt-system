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
@Table(name = "cost_code")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostCode extends BaseEntity {
  private UUID orgId;
  private String code;
  private String name;
  private String parentCode;
  private Integer level;
  private Boolean isEnabled;
}
