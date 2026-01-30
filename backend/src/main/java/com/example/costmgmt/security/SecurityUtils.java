package com.example.costmgmt.security;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
  private SecurityUtils() {}

  public static Optional<SecurityUser> getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !(auth.getPrincipal() instanceof SecurityUser)) {
      return Optional.empty();
    }
    return Optional.of((SecurityUser) auth.getPrincipal());
  }

  public static SecurityUser requireUser() {
    return getCurrentUser().orElseThrow(() ->
        new BusinessException(ErrorCode.UNAUTHORIZED, "unauthorized"));
  }
}
