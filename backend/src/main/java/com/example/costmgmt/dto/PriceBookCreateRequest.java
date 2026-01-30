package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;

public record PriceBookCreateRequest(
    @NotBlank String region,
    @NotBlank String priceMonth,
    @NotBlank String source
) {}
