package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PresignRequest(
    @NotBlank String filename,
    @NotBlank String contentType,
    @NotNull Long size
) {}
