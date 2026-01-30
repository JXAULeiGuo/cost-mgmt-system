package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.domain.model.Invoice;
import com.example.costmgmt.domain.model.Payment;
import com.example.costmgmt.domain.model.PaymentApplication;
import com.example.costmgmt.dto.InvoiceCreateRequest;
import com.example.costmgmt.dto.PaymentApplicationCreateRequest;
import com.example.costmgmt.dto.PaymentCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.FinanceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class FinanceController {
  private final FinanceService financeService;

  public FinanceController(FinanceService financeService) {
    this.financeService = financeService;
  }

  @PostMapping("/payments/applications")
  public ApiResponse<PaymentApplication> createApplication(
      @Valid @RequestBody PaymentApplicationCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(financeService.createApplication(request, user.getUserId()));
  }

  @PostMapping("/payments")
  public ApiResponse<Payment> createPayment(@Valid @RequestBody PaymentCreateRequest request) {
    return ApiResponse.ok(financeService.createPayment(request));
  }

  @PostMapping("/invoices")
  public ApiResponse<Invoice> createInvoice(@Valid @RequestBody InvoiceCreateRequest request) {
    return ApiResponse.ok(financeService.createInvoice(request));
  }
}
