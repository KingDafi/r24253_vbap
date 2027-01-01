package com.r24253.vbap.authentication.service;

import com.r24253.vbap.dto.LoginRequest;
import com.r24253.vbap.dto.RegisterRequest;
import com.r24253.vbap.dto.TokenResponse;
import com.r24253.vbap.user.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);
}
