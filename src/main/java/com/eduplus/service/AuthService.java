package com.eduplus.service;

import com.eduplus.dto.request.LoginRequest;
import com.eduplus.dto.request.RefreshTokenRequest;
import com.eduplus.dto.request.RegisterRequest;
import com.eduplus.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
}