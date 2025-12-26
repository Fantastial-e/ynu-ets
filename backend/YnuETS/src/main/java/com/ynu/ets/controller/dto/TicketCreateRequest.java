package com.ynu.ets.controller.dto;

import lombok.Data;


@Data
public class TicketCreateRequest {
    private String title;          // 标题
    private String description;    // 描述
    private String category;       // 分类 (HARDWARE, SOFTWARE等)
    private String priority;       // 优先级 (LOW, MEDIUM等)
    private String attachmentUrls; // 附件图片URL字符串
}