package com.ynu.ets.service;

import com.ynu.ets.entity.SysUser;
import java.util.List;

public interface SysUserService {
    List<SysUser> list();
    SysUser getById(Long id);
    void save(SysUser user);
    void update(SysUser user);
    void deleteById(Long id);
}