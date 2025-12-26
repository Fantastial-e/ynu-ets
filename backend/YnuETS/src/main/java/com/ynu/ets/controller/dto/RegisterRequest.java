package com.ynu.ets.controller.dto;

import lombok.Data;


@Data
public class RegisterRequest {
    private String username;     // 用户账号
    private String password;     // 密码
    private String nickName;     // 用户昵称
    private String realName;     // 真实姓名
    private String email;        // 用户邮箱
    private String phoneNumber;  // 手机号码
    private String sex;          // 用户性别 (0男 1女 2未知)
    private String avatar;       // 头像地址
    private Long roleId;         // 角色ID (对应数据库字段，必填)
    private String status;       // 账号状态
    private String remark;       // 备注信息
}