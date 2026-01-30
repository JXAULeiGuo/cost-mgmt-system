package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.common.PageResponse;
import com.example.costmgmt.domain.model.AuditLog;
import com.example.costmgmt.repository.AuditLogRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
  private final AuditLogRepository auditLogRepository;

  public AuditController(AuditLogRepository auditLogRepository) {
    this.auditLogRepository = auditLogRepository;
  }

  @GetMapping("/logs")
  public ApiResponse<PageResponse<AuditLog>> logs(
      @RequestParam(name = "bizType") @NotBlank String bizType,
      @RequestParam(name = "bizId") @NotNull UUID bizId,
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "pageSize", defaultValue = "50") int pageSize) {
    var result = auditLogRepository.findByBizTypeAndBizId(bizType, bizId,
        PageRequest.of(page - 1, pageSize));
    return ApiResponse.ok(PageResponse.fromPage(result));
  }
}
