package com.codinghome.service;

import com.codinghome.dto.LoginRequest;
import com.codinghome.dto.RegisterRequest;
import com.codinghome.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginRequest request);

    LoginVO register(RegisterRequest request);
}
