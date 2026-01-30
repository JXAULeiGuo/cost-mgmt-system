package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;

public record ResourceCreateRequest(
    @NotBlank String type,
    @NotBlank String code,
    @NotBlank String name,
    String spec,
    @NotBlank String unit
) {}
