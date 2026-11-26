package com.example.demo.controller;

import com.example.demo.entity.Ticket;
import com.example.demo.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/trips/{tripId}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse bookTicket(
            @PathVariable("tripId") Integer tripId, @RequestBody BookTicketRequest request) {
        if (request.userId() == null || request.userId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажи положительный userId");
        }

        Ticket ticket = ticketService.bookTicket(tripId, request.userId());
        return new TicketResponse(ticket.getId(), tripId, request.userId(), ticket.getDate());
    }

    @DeleteMapping("/tickets/{ticketId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelTicket(@PathVariable("ticketId") Integer ticketId) {
        ticketService.cancelTicket(ticketId);
    }

    public record BookTicketRequest(Integer userId) {
    }

    public record TicketResponse(Integer id, Integer tripId, Integer userId, Integer date) {
    }
}
