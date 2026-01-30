package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AttachmentCreateRequest(
    @NotBlank String bizType,
    @NotNull UUID bizId,
    @NotNull UUID fileId
) {}
