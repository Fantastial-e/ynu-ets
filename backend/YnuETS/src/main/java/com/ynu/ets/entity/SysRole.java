package com.ynu.ets.entity;

import com.ynu.ets.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_role")
public class SysRole extends BaseEntity {

    private String roleCode; // ADMIN, STAFF, HANDLER

    private String roleName; // 管理员, 员工, 处理人

    private String description;
}