package com.bengkel.inventory.module.auth.service;

import com.bengkel.inventory.module.auth.dto.LoginRequest;
import com.bengkel.inventory.module.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout(String token);
}
