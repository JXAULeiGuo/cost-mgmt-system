package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "org")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Org extends BaseEntity {
  private String name;
  private String status;
}
