package com.example.costmgmt.service;

import com.example.costmgmt.domain.model.AuditLog;
import com.example.costmgmt.repository.AuditLogRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
  private final AuditLogRepository auditLogRepository;

  public AuditService(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  public void log(String action, String bizType, UUID bizId, UUID orgId, UUID userId,
                  String summaryBefore, String summaryAfter) {
    AuditLog log = AuditLog.builder()
        .orgId(orgId)
        .userId(userId)
        .action(action)
        .bizType(bizType)
        .bizId(bizId)
        .summaryBefore(summaryBefore)
        .summaryAfter(summaryAfter)
        .build();
    auditLogRepository.save(log);
  }
}
