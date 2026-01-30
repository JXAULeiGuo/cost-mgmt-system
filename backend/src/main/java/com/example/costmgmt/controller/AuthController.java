package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.dto.LoginRequest;
import com.example.costmgmt.dto.LoginResponse;
import com.example.costmgmt.dto.UserDTO;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    return ApiResponse.ok(authService.login(request));
  }

  @GetMapping("/me")
  public ApiResponse<UserDTO> me() {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(authService.getCurrentUser(user.getUserId()));
  }
}
