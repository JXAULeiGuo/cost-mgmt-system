package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record MeasurementCreateRequest(
    @NotNull UUID projectId,
    @NotNull UUID sectionId,
    @NotNull UUID contractId,
    @NotBlank String periodNo,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate
) {}
