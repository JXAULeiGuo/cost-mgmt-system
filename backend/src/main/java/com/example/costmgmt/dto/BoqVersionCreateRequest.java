package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record BoqVersionCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID sectionId,
    @NotBlank String versionNo,
    @NotBlank String name,
    UUID feeRuleId,
    UUID taxRuleId
) {}
