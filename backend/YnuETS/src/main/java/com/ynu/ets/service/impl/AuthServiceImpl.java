package com.ynu.ets.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ynu.ets.common.Result;
import com.ynu.ets.entity.SysUser;
import com.ynu.ets.repository.SysUserRepository;
import com.ynu.ets.security.JwtUtils;
import com.ynu.ets.service.AuthService;
import com.ynu.ets.controller.dto.RegisterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public Result<String> register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            return Result.error("用户名已存在");
        }
        SysUser user = new SysUser();
        BeanUtil.copyProperties(registerRequest, user);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setDelFlag("0");
        user.setStatus("0");
        userRepository.save(user);
        return Result.ok("注册成功");
    }

    @Override
    public Result<Map<String, Object>> login(String username, String password) {
        Optional<SysUser> userOptional = userRepository.findByUsername(username);
        if (userOptional.isEmpty()) return Result.error("用户不存在");
        
        SysUser user = userOptional.get();
        if (!passwordEncoder.matches(password, user.getPassword())) return Result.error("密码错误");
        if ("1".equals(user.getStatus())) return Result.error("账号已被禁用");

        String token = jwtUtils.createToken(user.getUsername(), user.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("nickName", user.getNickName());
        response.put("realName", user.getRealName());
        response.put("email", user.getEmail());
        response.put("phoneNumber", user.getPhoneNumber());
        response.put("sex", user.getSex());
        response.put("avatar", user.getAvatar());
        response.put("roleId", user.getRoleId());

        return Result.ok(response);
    }
}