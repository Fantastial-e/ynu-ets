package com.ynu.ets.controller.dto;

import lombok.Data;


@Data
public class TicketResolveRequest {
    private Long ticketId;
    private String resultDesc; // 处理结果描述
}