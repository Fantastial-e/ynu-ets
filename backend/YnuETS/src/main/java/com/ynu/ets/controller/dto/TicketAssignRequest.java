package com.ynu.ets.controller.dto;

import lombok.Data;


@Data
public class TicketAssignRequest {
    private Long ticketId;
    
    // 策略类型: "random" (随机) 或 "minLoad" (负载最小)
    private String strategyType; 
}