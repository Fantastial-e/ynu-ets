package com.ynu.ets.entity;

import com.ynu.ets.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menu")
public class SysMenu extends BaseEntity {

    private Long parentId; // 父菜单ID

    private String menuName;

    private String path; // 路由路径

    private String component; // Vue组件路径

    private String perms; // 权限标识 (如 ticket:list)

    private Integer type; // 0:目录 1:菜单 2:按钮

    private String icon;

    private Integer sortOrder;
}