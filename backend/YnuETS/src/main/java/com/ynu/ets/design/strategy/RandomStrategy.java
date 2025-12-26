package com.ynu.ets.design.strategy;

import com.ynu.ets.entity.SysUser;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;


@Component("randomStrategy")
public class RandomStrategy implements AssignmentStrategy {

    private final Random random = new Random();

    @Override
    public SysUser assign(List<SysUser> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw new RuntimeException("没有可用的处理人");
        }
        int index = random.nextInt(candidates.size());
        return candidates.get(index);
    }
}