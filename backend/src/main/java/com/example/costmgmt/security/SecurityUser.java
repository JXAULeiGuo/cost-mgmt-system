package com.example.costmgmt.security;

import java.util.UUID;

public class SecurityUser {
  private final UUID userId;
  private final UUID orgId;
  private final String username;
  private final String displayName;

  public SecurityUser(UUID userId, UUID orgId, String username, String displayName) {
    this.userId = userId;
    this.orgId = orgId;
    this.username = username;
    this.displayName = displayName;
  }

  public UUID getUserId() {
    return userId;
  }

  public UUID getOrgId() {
    return orgId;
  }

  public String getUsername() {
    return username;
  }

  public String getDisplayName() {
    return displayName;
  }
}
