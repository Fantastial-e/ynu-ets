package com.ynu.ets.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.ynu.ets.entity.SysUser;
import com.ynu.ets.repository.SysUserRepository;
import com.ynu.ets.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<SysUser> list() {
        return userRepository.findAll();
    }

    @Override
    public SysUser getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    @Override
    public void save(SysUser user) {

        if (StrUtil.isNotEmpty(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        user.setDelFlag("0");
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void update(SysUser user) {

        SysUser dbUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("要修改的用户不存在"));


        if (StrUtil.isNotEmpty(user.getPassword()) && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }


        BeanUtil.copyProperties(user, dbUser, CopyOptions.create().setIgnoreNullValue(true));


        userRepository.save(dbUser);
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}