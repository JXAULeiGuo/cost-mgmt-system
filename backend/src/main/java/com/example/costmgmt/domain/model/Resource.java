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
@Table(name = "resource")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resource extends BaseEntity {
  private UUID orgId;
  private String type;
  private String code;
  private String name;
  private String spec;
  private String unit;
  private Boolean isEnabled;
}
