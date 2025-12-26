/** Path: ./src/main/java/com/ynu/ets/controller/TicketController.java **/
package com.ynu.ets.controller;

import com.ynu.ets.common.Result;
import com.ynu.ets.controller.dto.TicketAssignRequest;
import com.ynu.ets.controller.dto.TicketCreateRequest;
import com.ynu.ets.controller.dto.TicketResolveRequest;
import com.ynu.ets.entity.Ticket;
import com.ynu.ets.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    private Long getCurrentUserId(HttpServletRequest request) {
        Object userId = request.getAttribute("currentUserId");
        if (userId == null) throw new RuntimeException("登录凭证已失效");
        return Long.valueOf(userId.toString());
    }


    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<String> create(@RequestBody TicketCreateRequest dto, HttpServletRequest request) {
        ticketService.createTicket(dto, getCurrentUserId(request));
        return Result.ok("工单创建成功");
    }

    @PostMapping("/revoke/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<String> revoke(@PathVariable Long id, HttpServletRequest request) {
        ticketService.revokeTicket(id, getCurrentUserId(request));
        return Result.ok("工单已撤销");
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<List<Ticket>> myTickets(HttpServletRequest request) {
        return Result.ok(ticketService.listMyTickets(getCurrentUserId(request)));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<Ticket>> allTickets() {
        return Result.ok(ticketService.listAll());
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> assign(@RequestBody TicketAssignRequest dto) {
        ticketService.assignTicket(dto);
        return Result.ok("分配成功");
    }

    @PostMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> approve(@PathVariable Long id) {
        ticketService.approveTicket(id);
        return Result.ok("审批通过");
    }

    @GetMapping("/tasks")
    @PreAuthorize("hasAnyRole('ADMIN', 'HANDLER')")
    public Result<List<Ticket>> myTasks(HttpServletRequest request) {
        return Result.ok(ticketService.listMyTasks(getCurrentUserId(request)));
    }

    @PostMapping("/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HANDLER')")
    public Result<String> resolve(@RequestBody TicketResolveRequest dto, HttpServletRequest request) {
        ticketService.resolveTicket(dto, getCurrentUserId(request));
        return Result.ok("处理完成");
    }
    
    @GetMapping("/detail/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'HANDLER')")
    public Result<Ticket> detail(@PathVariable Long id) {
        return Result.ok(ticketService.getDetail(id));
    }

    @PostMapping("/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> reject(@PathVariable Long id) {
        ticketService.rejectTicket(id);
        return Result.ok("审批已驳回");
    }
}