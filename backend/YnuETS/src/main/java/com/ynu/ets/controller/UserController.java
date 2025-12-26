package com.ynu.ets.controller;

import com.ynu.ets.common.Result;
import com.ynu.ets.entity.SysUser;
import com.ynu.ets.service.SysUserService;
import com.ynu.ets.aspect.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService userService;

    @Log(title = "查询用户列表", businessType = "SELECT")
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<SysUser>> list() {
        return Result.ok(userService.list());
    }


    @Log(title = "查询用户详情", businessType = "SELECT")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<SysUser> getInfo(@PathVariable Long id) {
        return Result.ok(userService.getById(id));
    }

    @Log(title = "新增用户", businessType = "INSERT")
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> add(@RequestBody SysUser user) {
        userService.save(user);
        return Result.ok("添加成功");
    }


    @Log(title = "修改用户", businessType = "UPDATE")
    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<String> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.ok("修改成功");
    }

    @Log(title = "删除用户", businessType = "DELETE")
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return Result.ok("删除成功");
    }
}