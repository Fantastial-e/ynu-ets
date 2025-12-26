package com.ynu.ets.design.strategy;

import com.ynu.ets.entity.SysUser;
import com.ynu.ets.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Component("minLoadStrategy")
public class MinLoadStrategy implements AssignmentStrategy {

    @Autowired
    private TicketRepository ticketRepository;

    @Override
    public SysUser assign(List<SysUser> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException("没有可用的处理人");
        }

        SysUser bestCandidate = null;
        int minCount = Integer.MAX_VALUE;

        for (SysUser user : candidates) {

            int count = ticketRepository.findByHandlerId(user.getId()).size();
            
            if (count < minCount) {
                minCount = count;
                bestCandidate = user;
            }
        }
        return bestCandidate;
    }
}