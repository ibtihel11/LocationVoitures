package com.agence.location.service.interfaces;

import com.agence.location.dto.request.LoginRequest;
import com.agence.location.dto.request.RefreshTokenRequest;
import com.agence.location.dto.request.RegisterRequest;
import com.agence.location.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshTokenRequest request);
}
