package com.example.costmgmt.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record WorkflowActRequest(
    @NotNull UUID taskId,
    String comment
) {}
