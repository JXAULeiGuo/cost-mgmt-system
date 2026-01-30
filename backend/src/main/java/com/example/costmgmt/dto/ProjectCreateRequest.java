package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record ProjectCreateRequest(
    @NotBlank String code,
    @NotBlank String name,
    String location,
    String ownerUnit,
    String contractorUnit,
    LocalDate startDate,
    LocalDate endDate
) {}
