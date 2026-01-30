package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID contractId,
    @NotBlank String invoiceNo,
    @NotNull LocalDate invoiceDate,
    @NotNull BigDecimal amountExclTax,
    @NotNull BigDecimal taxAmount,
    @NotNull BigDecimal amountInclTax,
    UUID fileId,
    String remark
) {}
