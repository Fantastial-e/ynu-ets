package com.ynu.ets.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.ynu.ets.controller.dto.TicketAssignRequest;
import com.ynu.ets.controller.dto.TicketCreateRequest;
import com.ynu.ets.controller.dto.TicketResolveRequest;
import com.ynu.ets.design.state.TicketContext;
import com.ynu.ets.design.state.TicketState;
import com.ynu.ets.design.strategy.AssignmentStrategy;
import com.ynu.ets.entity.SysUser;
import com.ynu.ets.entity.Ticket;
import com.ynu.ets.repository.SysUserRepository;
import com.ynu.ets.repository.TicketRepository;
import com.ynu.ets.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TicketServiceImpl implements TicketService {

    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private SysUserRepository userRepository;
    @Autowired
    private TicketContext ticketContext;
    @Autowired
    private Map<String, AssignmentStrategy> strategyMap;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTicket(TicketCreateRequest request, Long userId) {
        Ticket ticket = new Ticket();

        BeanUtil.copyProperties(request, ticket);
        
        ticket.setCreatorId(userId);
        ticket.setStatus("CREATED");
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignTicket(TicketAssignRequest request) {
        Ticket ticket = getTicketById(request.getTicketId());
        List<SysUser> handlers = userRepository.findAll().stream()
                .filter(u -> u.getRoleId() != null && u.getRoleId() == 3L) 
                .collect(Collectors.toList());

        if (handlers.isEmpty()) throw new RuntimeException("系统暂无技术处理人员");

        AssignmentStrategy strategy = strategyMap.get(request.getStrategyType() + "Strategy");
        if (strategy == null) throw new RuntimeException("未知的分配策略");

        SysUser selectedHandler = strategy.assign(handlers);
        TicketState state = ticketContext.getState(ticket.getStatus());
        state.assign(ticket, selectedHandler.getId()); 
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resolveTicket(TicketResolveRequest request, Long userId) {
        Ticket ticket = getTicketById(request.getTicketId());
        if (!userId.equals(ticket.getHandlerId())) throw new RuntimeException("权限越界：非此工单处理人");

        TicketState state = ticketContext.getState(ticket.getStatus());
        state.resolve(ticket, request.getResultDesc());
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTicket(Long ticketId) {
        Ticket ticket = getTicketById(ticketId);
        ticketContext.getState(ticket.getStatus()).approve(ticket);
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTicket(Long ticketId) {
        Ticket ticket = getTicketById(ticketId);
        ticketContext.getState(ticket.getStatus()).reject(ticket);
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeTicket(Long ticketId, Long userId) {
        Ticket ticket = getTicketById(ticketId);
        if (!userId.equals(ticket.getCreatorId())) throw new RuntimeException("只能撤销自己的工单");
        ticketContext.getState(ticket.getStatus()).revoke(ticket);
        ticketRepository.save(ticket);
    }

    @Override public List<Ticket> listMyTickets(Long userId) { return ticketRepository.findByCreatorId(userId); }
    @Override public List<Ticket> listMyTasks(Long handlerId) { return ticketRepository.findByHandlerId(handlerId); }
    @Override public List<Ticket> listAll() { return ticketRepository.findAll(); }
    @Override public Ticket getDetail(Long id) { return getTicketById(id); }

    private Ticket getTicketById(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new RuntimeException("工单不存在"));
    }
}