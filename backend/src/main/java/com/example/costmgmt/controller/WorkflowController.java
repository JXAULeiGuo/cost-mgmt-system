package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.domain.model.ApprovalTask;
import com.example.costmgmt.dto.WorkflowActRequest;
import com.example.costmgmt.dto.WorkflowSubmitRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.WorkflowService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {
  private final WorkflowService workflowService;

  public WorkflowController(WorkflowService workflowService) {
    this.workflowService = workflowService;
  }

  @PostMapping("/submit")
  public ApiResponse<List<ApprovalTask>> submit(@Valid @RequestBody WorkflowSubmitRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(workflowService.submit(request, user.getOrgId(), user.getUserId()));
  }

  @PostMapping("/approve")
  public ApiResponse<Void> approve(@Valid @RequestBody WorkflowActRequest request) {
    var user = SecurityUtils.requireUser();
    workflowService.approve(request, user.getOrgId(), user.getUserId());
    return ApiResponse.ok(null);
  }

  @PostMapping("/reject")
  public ApiResponse<Void> reject(@Valid @RequestBody WorkflowActRequest request) {
    var user = SecurityUtils.requireUser();
    workflowService.reject(request, user.getOrgId(), user.getUserId());
    return ApiResponse.ok(null);
  }
}
