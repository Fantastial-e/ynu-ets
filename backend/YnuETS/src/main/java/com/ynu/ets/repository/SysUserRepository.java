package com.ynu.ets.repository;

import com.ynu.ets.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface SysUserRepository extends JpaRepository<SysUser, Long> {


    boolean existsByUsername(String username);

    Optional<SysUser> findByUsername(String username);
}