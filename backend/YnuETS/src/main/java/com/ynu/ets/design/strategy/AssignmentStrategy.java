package com.ynu.ets.design.strategy;

import com.ynu.ets.entity.SysUser;
import java.util.List;


public interface AssignmentStrategy {

    SysUser assign(List<SysUser> candidates);
}