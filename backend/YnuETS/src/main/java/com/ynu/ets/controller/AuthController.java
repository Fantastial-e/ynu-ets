package com.ynu.ets.controller;

import com.ynu.ets.common.Result;
import com.ynu.ets.controller.dto.LoginRequest;
import com.ynu.ets.controller.dto.RegisterRequest;
import com.ynu.ets.service.AuthService;
import com.ynu.ets.aspect.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;


    @Log(title = "用户登录", businessType = "LOGIN")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        return authService.login(request.getUsername(), request.getPassword());
    }

    @Log(title = "用户注册", businessType = "INSERT")
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.ok("退出成功");
    }
}