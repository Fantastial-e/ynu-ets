package com.ynu.ets.entity;

import com.ynu.ets.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_user")
public class SysUser extends BaseEntity {

    @Column(unique = true, nullable = false, length = 50)
    private String username;     // 用户账号

    @Column(nullable = false, length = 100)
    private String password;     // 密码 (加密存储)

    private String nickName;     // 用户昵称

    private String realName;     // 真实姓名

    private String email;        // 用户邮箱

    private String phoneNumber;  // 手机号码

    private String sex;          // 用户性别 (0男 1女 2未知)

    private String avatar;       // 头像地址 (OSS路径)

    private String status;       // 帐号状态 (0正常 1停用)

    private Long roleId;         // 角色ID (对应 sys_role 表)

    private String remark;       // 备注信息

    @Column(length = 1)
    private String delFlag;      // 删除标志 (0代表存在 2代表删除)
}