package com.ynu.ets.repository;

import com.ynu.ets.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SysRoleRepository extends JpaRepository<SysRole, Long> {

    SysRole findByRoleCode(String roleCode);
}