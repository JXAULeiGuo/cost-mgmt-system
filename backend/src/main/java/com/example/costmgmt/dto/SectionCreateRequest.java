package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;

public record SectionCreateRequest(
    @NotBlank String code,
    @NotBlank String name
) {}
