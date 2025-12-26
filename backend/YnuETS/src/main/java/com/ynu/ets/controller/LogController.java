package com.ynu.ets.controller;

import com.ynu.ets.common.Result;
import com.ynu.ets.entity.SysLog;
import com.ynu.ets.repository.SysLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/logs")
public class LogController {

    @Autowired
    private SysLogRepository sysLogRepository;


    @GetMapping("/list")
    public Result<List<SysLog>> getLogList() {
        List<SysLog> logs = sysLogRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
        return Result.success(logs);
    }
}