package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CostCodeCreateRequest(
    @NotBlank String code,
    @NotBlank String name,
    String parentCode,
    @NotNull Integer level
) {}
