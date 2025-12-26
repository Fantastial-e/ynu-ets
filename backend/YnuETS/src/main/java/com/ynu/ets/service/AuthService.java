package com.ynu.ets.service;

import com.ynu.ets.common.Result;
import com.ynu.ets.controller.dto.RegisterRequest;
import java.util.Map;


public interface AuthService {


    Result<String> register(RegisterRequest registerRequest);

    Result<Map<String, Object>> login(String username, String password);
}