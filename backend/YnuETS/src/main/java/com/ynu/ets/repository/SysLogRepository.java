package com.ynu.ets.repository;

import com.ynu.ets.entity.SysLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface SysLogRepository extends JpaRepository<SysLog, Long> {
}