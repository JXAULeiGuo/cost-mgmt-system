package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID contractId,
    UUID paymentApplicationId,
    @NotNull LocalDate payDate,
    @NotBlank String payee,
    String bankAccountMasked,
    @NotNull BigDecimal amountInclTax,
    UUID voucherFileId,
    String remark
) {}
