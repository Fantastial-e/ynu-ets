package com.ynu.ets.design.state;

import com.ynu.ets.entity.Ticket;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class TicketContext {

    private final Map<String, TicketState> stateMap = new ConcurrentHashMap<>();

    public TicketContext() {
        stateMap.put("CREATED", new CreatedState());
        stateMap.put("ASSIGNED", new AssignedState());
        stateMap.put("RESOLVED", new ResolvedState());
        stateMap.put("APPROVED", new ApprovedState());
        stateMap.put("REJECTED", new RejectedState());
        stateMap.put("CANCELLED", new CancelledState());
        stateMap.put("CLOSED", new ClosedState());
    }

    public TicketState getState(String status) {
        TicketState state = stateMap.get(status);
        if (state == null) {
            throw new RuntimeException("未知状态: " + status);
        }
        return state;
    }

    public static class CreatedState implements TicketState {
        @Override
        public String getStateName() { return "CREATED"; }

        @Override
        public void assign(Ticket ticket, Long handlerId) {
            ticket.setStatus("ASSIGNED");
            ticket.setHandlerId(handlerId);
        }

        @Override
        public void revoke(Ticket ticket) {
            ticket.setStatus("CANCELLED");
        }
        
        @Override
        public void close(Ticket ticket) {
            ticket.setStatus("CLOSED");
        }
    }

    public static class AssignedState implements TicketState {
        @Override
        public String getStateName() { return "ASSIGNED"; }

        @Override
        public void resolve(Ticket ticket, String resultDesc) {
            ticket.setStatus("RESOLVED");
            ticket.setResultDesc(resultDesc);
        }
        
        @Override
        public void close(Ticket ticket) {
            ticket.setStatus("CLOSED");
        }
    }

    public static class ResolvedState implements TicketState {
        @Override
        public String getStateName() { return "RESOLVED"; }

        @Override
        public void approve(Ticket ticket) {
            ticket.setStatus("APPROVED");
        }

        @Override
        public void reject(Ticket ticket) {
            ticket.setStatus("REJECTED");
            ticket.setStatus("ASSIGNED"); 
        }
        
        @Override
        public void close(Ticket ticket) {
            ticket.setStatus("CLOSED");
        }
    }

    public static class ApprovedState implements TicketState {
        @Override public String getStateName() { return "APPROVED"; }
    }
    public static class RejectedState implements TicketState {
        @Override public String getStateName() { return "REJECTED"; }
    }
    public static class CancelledState implements TicketState {
        @Override public String getStateName() { return "CANCELLED"; }
    }
    public static class ClosedState implements TicketState {
        @Override public String getStateName() { return "CLOSED"; }
    }
}