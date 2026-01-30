package com.example.costmgmt.dto;

import java.util.UUID;

public record UserDTO(UUID id, UUID orgId, String username, String displayName) {}
