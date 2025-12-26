package com.ynu.ets.service;

import com.ynu.ets.controller.dto.TicketAssignRequest;
import com.ynu.ets.controller.dto.TicketCreateRequest;
import com.ynu.ets.controller.dto.TicketResolveRequest;
import com.ynu.ets.entity.Ticket;

import java.util.List;

public interface TicketService {
    

    void createTicket(TicketCreateRequest request, Long userId);


    void assignTicket(TicketAssignRequest request);


    void resolveTicket(TicketResolveRequest request, Long userId);


    void approveTicket(Long ticketId);

    void rejectTicket(Long ticketId);


    void revokeTicket(Long ticketId, Long userId);


    List<Ticket> listMyTickets(Long userId);


    List<Ticket> listMyTasks(Long handlerId);


    List<Ticket> listAll();

    Ticket getDetail(Long id);
}