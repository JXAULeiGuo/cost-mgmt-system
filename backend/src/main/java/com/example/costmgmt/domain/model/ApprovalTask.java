package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "approval_task")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalTask extends BaseEntity {
  private String bizType;
  private UUID bizId;
  private String nodeKey;
  private String nodeName;
  private UUID assigneeUserId;
  private UUID assigneeRoleId;
  private String status;
  private String comment;
  private OffsetDateTime actedAt;
}
