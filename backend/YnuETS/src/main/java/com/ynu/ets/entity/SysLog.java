package com.ynu.ets.entity;

import com.ynu.ets.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;


@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_log")
public class SysLog extends BaseEntity {

    private String title;           // 模块标题
    private String businessType;    // 业务类型
    private String method;          // 目标方法
    private String requestMethod;   // GET/POST
    private String operName;        // 操作人
    private String operUrl;         // 请求路径
    private String operIp;          // 操作IP
    
    @Column(columnDefinition = "TEXT")
    private String operParam;       // 请求参数
    
    @Column(columnDefinition = "TEXT")
    private String jsonResult;      // 返回结果
    
    private Integer status;         // 状态 (0成功 1失败)
    private String errorMsg;        // 错误堆栈
    private Long costTime;          // 耗时(ms)
    private LocalDateTime operTime; // 操作时间
}