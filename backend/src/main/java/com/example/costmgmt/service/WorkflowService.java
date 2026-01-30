package com.example.costmgmt.service;

import com.example.costmgmt.common.BizTypes;
import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.ApprovalTask;
import com.example.costmgmt.domain.model.BoqVersion;
import com.example.costmgmt.domain.model.Contract;
import com.example.costmgmt.domain.model.Measurement;
import com.example.costmgmt.domain.model.PaymentApplication;
import com.example.costmgmt.domain.model.Variation;
import com.example.costmgmt.dto.WorkflowActRequest;
import com.example.costmgmt.dto.WorkflowSubmitRequest;
import com.example.costmgmt.repository.ApprovalTaskRepository;
import com.example.costmgmt.repository.BoqVersionRepository;
import com.example.costmgmt.repository.ContractRepository;
import com.example.costmgmt.repository.MeasurementRepository;
import com.example.costmgmt.repository.PaymentApplicationRepository;
import com.example.costmgmt.repository.VariationRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowService {
  private final ApprovalTaskRepository taskRepository;
  private final BoqVersionRepository boqVersionRepository;
  private final ContractRepository contractRepository;
  private final VariationRepository variationRepository;
  private final MeasurementRepository measurementRepository;
  private final PaymentApplicationRepository paymentApplicationRepository;
  private final AuditService auditService;

  public WorkflowService(ApprovalTaskRepository taskRepository,
                         BoqVersionRepository boqVersionRepository,
                         ContractRepository contractRepository,
                         VariationRepository variationRepository,
                         MeasurementRepository measurementRepository,
                         PaymentApplicationRepository paymentApplicationRepository,
                         AuditService auditService) {
    this.taskRepository = taskRepository;
    this.boqVersionRepository = boqVersionRepository;
    this.contractRepository = contractRepository;
    this.variationRepository = variationRepository;
    this.measurementRepository = measurementRepository;
    this.paymentApplicationRepository = paymentApplicationRepository;
    this.auditService = auditService;
  }

  @Transactional
  public List<ApprovalTask> submit(WorkflowSubmitRequest request, UUID orgId, UUID userId) {
    OffsetDateTime now = OffsetDateTime.now();
    switch (request.bizType()) {
      case BizTypes.BOQ_VERSION -> {
        BoqVersion version = boqVersionRepository.findById(request.bizId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq version not found"));
        ensureStatus(version.getStatus(), "DRAFT");
        version.setStatus("IN_REVIEW");
        version.setSubmittedAt(now);
        boqVersionRepository.save(version);
      }
      case BizTypes.CONTRACT -> {
        Contract contract = contractRepository.findById(request.bizId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "contract not found"));
        ensureStatus(contract.getStatus(), "DRAFT");
        contract.setStatus("IN_REVIEW");
        contractRepository.save(contract);
      }
      case BizTypes.VARIATION -> {
        Variation variation = variationRepository.findById(request.bizId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "variation not found"));
        ensureStatus(variation.getStatus(), "DRAFT");
        variation.setStatus("IN_REVIEW");
        variation.setSubmittedAt(now);
        variationRepository.save(variation);
      }
      case BizTypes.MEASUREMENT -> {
        Measurement measurement = measurementRepository.findById(request.bizId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "measurement not found"));
        ensureStatus(measurement.getStatus(), "DRAFT");
        measurement.setStatus("IN_REVIEW");
        measurement.setSubmittedAt(now);
        measurementRepository.save(measurement);
      }
      case BizTypes.PAYMENT_APPLICATION -> {
        PaymentApplication app = paymentApplicationRepository.findById(request.bizId())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "payment application not found"));
        ensureStatus(app.getStatus(), "DRAFT");
        app.setStatus("IN_REVIEW");
        app.setSubmittedAt(now);
        paymentApplicationRepository.save(app);
      }
      default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "unknown bizType");
    }

    ApprovalTask task = ApprovalTask.builder()
        .bizType(request.bizType())
        .bizId(request.bizId())
        .nodeKey("SUBMIT")
        .nodeName("Submit")
        .assigneeUserId(null)
        .assigneeRoleId(null)
        .status("PENDING")
        .comment(request.comment())
        .build();
    ApprovalTask saved = taskRepository.save(task);

    auditService.log("SUBMIT", request.bizType(), request.bizId(), orgId, userId, null, null);
    return List.of(saved);
  }

  @Transactional
  public void approve(WorkflowActRequest request, UUID orgId, UUID userId) {
    ApprovalTask task = taskRepository.findById(request.taskId())
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "task not found"));
    ensureStatus(task.getStatus(), "PENDING");
    task.setStatus("APPROVED");
    task.setComment(request.comment());
    task.setActedAt(OffsetDateTime.now());
    taskRepository.save(task);

    updateBizStatus(task.getBizType(), task.getBizId(), "APPROVED");
    auditService.log("APPROVE", task.getBizType(), task.getBizId(), orgId, userId, null, null);
  }

  @Transactional
  public void reject(WorkflowActRequest request, UUID orgId, UUID userId) {
    ApprovalTask task = taskRepository.findById(request.taskId())
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "task not found"));
    ensureStatus(task.getStatus(), "PENDING");
    task.setStatus("REJECTED");
    task.setComment(request.comment());
    task.setActedAt(OffsetDateTime.now());
    taskRepository.save(task);

    updateBizStatus(task.getBizType(), task.getBizId(), "DRAFT");
    auditService.log("REJECT", task.getBizType(), task.getBizId(), orgId, userId, null, null);
  }

  private void updateBizStatus(String bizType, UUID bizId, String status) {
    OffsetDateTime now = OffsetDateTime.now();
    switch (bizType) {
      case BizTypes.BOQ_VERSION -> {
        BoqVersion version = boqVersionRepository.findById(bizId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "boq version not found"));
        version.setStatus(status);
        if ("APPROVED".equals(status)) {
          version.setApprovedAt(now);
        } else {
          version.setSubmittedAt(null);
          version.setApprovedAt(null);
        }
        boqVersionRepository.save(version);
      }
      case BizTypes.CONTRACT -> {
        Contract contract = contractRepository.findById(bizId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "contract not found"));
        contract.setStatus(status);
        contractRepository.save(contract);
      }
      case BizTypes.VARIATION -> {
        Variation variation = variationRepository.findById(bizId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "variation not found"));
        variation.setStatus(status);
        if ("APPROVED".equals(status)) {
          variation.setApprovedAt(now);
        } else {
          variation.setSubmittedAt(null);
          variation.setApprovedAt(null);
        }
        variationRepository.save(variation);
      }
      case BizTypes.MEASUREMENT -> {
        Measurement measurement = measurementRepository.findById(bizId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "measurement not found"));
        measurement.setStatus(status);
        if ("APPROVED".equals(status)) {
          measurement.setApprovedAt(now);
        } else {
          measurement.setSubmittedAt(null);
          measurement.setApprovedAt(null);
        }
        measurementRepository.save(measurement);
      }
      case BizTypes.PAYMENT_APPLICATION -> {
        PaymentApplication app = paymentApplicationRepository.findById(bizId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "payment application not found"));
        app.setStatus(status);
        if ("APPROVED".equals(status)) {
          app.setApprovedAt(now);
        } else {
          app.setSubmittedAt(null);
          app.setApprovedAt(null);
        }
        paymentApplicationRepository.save(app);
      }
      default -> throw new BusinessException(ErrorCode.BAD_REQUEST, "unknown bizType");
    }
  }

  private void ensureStatus(String current, String expected) {
    if (!expected.equals(current)) {
      throw new BusinessException(ErrorCode.CONFLICT, "status conflict");
    }
  }
}
