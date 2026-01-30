package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record VariationCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID sectionId,
    UUID contractId,
    @NotBlank String variationNo,
    @NotBlank String title,
    String reason,
    String type
) {}
