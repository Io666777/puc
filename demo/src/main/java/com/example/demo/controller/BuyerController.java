package com.example.demo.controller;

import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.TicketRepository.BuyerTicket;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BuyerController {

    private final TicketRepository ticketRepository;

    public BuyerController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/admin/buyers")
    public List<BuyerTicket> listBuyers() {
        return ticketRepository.findBuyerTickets();
    }
}
