package com.ynu.ets.entity;

import com.ynu.ets.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "ticket")
public class Ticket extends BaseEntity {

    @Column(nullable = false)
    private String title;          // 工单标题

    @Column(columnDefinition = "TEXT")
    private String description;    // 问题详细描述

    private String attachmentUrls; // 附件图片，逗号分隔

    private String status;         // 状态: CREATED, ASSIGNED, RESOLVED, CLOSED, REJECTED

    private String category;


    private String priority;

    private Long creatorId;        // 创建人ID

    private Long handlerId;        // 当前处理人ID

    @Column(columnDefinition = "TEXT")
    private String resultDesc;     // 处理结果/驳回理由
}