package com.ynu.ets.design.state;

import com.ynu.ets.entity.Ticket;


public interface TicketState {

    String getStateName();

    default void assign(Ticket ticket, Long handlerId) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[分配]操作");
    }

    default void revoke(Ticket ticket) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[撤销]操作");
    }

    default void resolve(Ticket ticket, String resultDesc) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[处理完成]操作");
    }

    default void approve(Ticket ticket) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[审批通过]操作");
    }

    default void reject(Ticket ticket) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[审批拒绝]操作");
    }

    default void close(Ticket ticket) {
        throw new RuntimeException("当前状态[" + getStateName() + "]不可执行[关闭]操作");
    }
}