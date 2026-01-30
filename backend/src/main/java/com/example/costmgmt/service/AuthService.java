package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.AppUser;
import com.example.costmgmt.dto.LoginRequest;
import com.example.costmgmt.dto.LoginResponse;
import com.example.costmgmt.dto.UserDTO;
import com.example.costmgmt.repository.AppUserRepository;
import com.example.costmgmt.security.JwtService;
import com.example.costmgmt.security.SecurityUser;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final AppUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(AppUserRepository userRepository,
                     PasswordEncoder passwordEncoder,
                     JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public LoginResponse login(LoginRequest request) {
    AppUser user = userRepository.findByOrgIdAndUsername(request.orgId(), request.username())
        .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "invalid credentials"));
    if (user.getPasswordHash() == null
        || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCode.UNAUTHORIZED, "invalid credentials");
    }
    SecurityUser securityUser = new SecurityUser(user.getId(), user.getOrgId(),
        user.getUsername(), user.getDisplayName());
    String token = jwtService.issueToken(securityUser);
    UserDTO userDTO = new UserDTO(user.getId(), user.getOrgId(), user.getUsername(),
        user.getDisplayName());
    return new LoginResponse(token, jwtService.getExpireSeconds(), userDTO);
  }

  public UserDTO toUserDTO(AppUser user) {
    return new UserDTO(user.getId(), user.getOrgId(), user.getUsername(), user.getDisplayName());
  }

  public UserDTO getCurrentUser(UUID userId) {
    AppUser user = userRepository.findById(userId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "user not found"));
    return toUserDTO(user);
  }
}
