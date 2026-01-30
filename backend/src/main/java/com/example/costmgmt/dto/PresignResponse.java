package com.example.costmgmt.dto;

import java.util.Map;
import java.util.UUID;

public record PresignResponse(UUID fileId, String uploadUrl, Map<String, String> headers) {}
