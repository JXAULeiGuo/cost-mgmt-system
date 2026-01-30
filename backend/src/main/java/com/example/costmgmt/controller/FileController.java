package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.domain.model.BizAttachment;
import com.example.costmgmt.dto.AttachmentCreateRequest;
import com.example.costmgmt.dto.PresignRequest;
import com.example.costmgmt.dto.PresignResponse;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.FileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FileController {
  private final FileService fileService;

  public FileController(FileService fileService) {
    this.fileService = fileService;
  }

  @PostMapping("/files/presign")
  public ApiResponse<PresignResponse> presign(@Valid @RequestBody PresignRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(fileService.presign(request, user.getOrgId(), user.getUserId()));
  }

  @PostMapping("/attachments")
  public ApiResponse<BizAttachment> attach(@Valid @RequestBody AttachmentCreateRequest request) {
    return ApiResponse.ok(fileService.attach(request));
  }
}
