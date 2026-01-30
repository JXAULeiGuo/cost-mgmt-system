package com.example.costmgmt.dto;

public record LoginResponse(String token, long expiresIn, UserDTO user) {}
