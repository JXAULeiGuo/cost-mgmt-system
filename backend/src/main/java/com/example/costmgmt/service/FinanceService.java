package com.example.costmgmt.service;

import com.example.costmgmt.domain.model.Invoice;
import com.example.costmgmt.domain.model.Payment;
import com.example.costmgmt.domain.model.PaymentApplication;
import com.example.costmgmt.dto.InvoiceCreateRequest;
import com.example.costmgmt.dto.PaymentApplicationCreateRequest;
import com.example.costmgmt.dto.PaymentCreateRequest;
import com.example.costmgmt.repository.InvoiceRepository;
import com.example.costmgmt.repository.PaymentApplicationRepository;
import com.example.costmgmt.repository.PaymentRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinanceService {
  private final PaymentApplicationRepository applicationRepository;
  private final PaymentRepository paymentRepository;
  private final InvoiceRepository invoiceRepository;

  public FinanceService(PaymentApplicationRepository applicationRepository,
                        PaymentRepository paymentRepository,
                        InvoiceRepository invoiceRepository) {
    this.applicationRepository = applicationRepository;
    this.paymentRepository = paymentRepository;
    this.invoiceRepository = invoiceRepository;
  }

  @Transactional
  public PaymentApplication createApplication(PaymentApplicationCreateRequest request, UUID createdBy) {
    PaymentApplication application = PaymentApplication.builder()
        .projectId(request.projectId())
        .sectionId(request.sectionId())
        .contractId(request.contractId())
        .measurementId(request.measurementId())
        .applyNo(request.applyNo())
        .status("DRAFT")
        .amountApplyInclTax(request.amountApplyInclTax())
        .remark(request.remark())
        .createdBy(createdBy)
        .build();
    return applicationRepository.save(application);
  }

  @Transactional
  public Payment createPayment(PaymentCreateRequest request) {
    Payment payment = Payment.builder()
        .projectId(request.projectId())
        .contractId(request.contractId())
        .paymentApplicationId(request.paymentApplicationId())
        .payDate(request.payDate())
        .payee(request.payee())
        .bankAccountMasked(request.bankAccountMasked())
        .amountInclTax(request.amountInclTax())
        .voucherFileId(request.voucherFileId())
        .remark(request.remark())
        .build();
    return paymentRepository.save(payment);
  }

  @Transactional
  public Invoice createInvoice(InvoiceCreateRequest request) {
    Invoice invoice = Invoice.builder()
        .projectId(request.projectId())
        .contractId(request.contractId())
        .invoiceNo(request.invoiceNo())
        .invoiceDate(request.invoiceDate())
        .amountExclTax(request.amountExclTax())
        .taxAmount(request.taxAmount())
        .amountInclTax(request.amountInclTax())
        .fileId(request.fileId())
        .remark(request.remark())
        .build();
    return invoiceRepository.save(invoice);
  }
}
