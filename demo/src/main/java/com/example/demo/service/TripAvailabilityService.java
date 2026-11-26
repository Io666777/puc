package com.example.demo.service;

import com.example.demo.entity.Trip;
import com.example.demo.repository.TicketRepository;
import org.springframework.stereotype.Service;

@Service
public class TripAvailabilityService {

    private final TicketRepository ticketRepository;

    public TripAvailabilityService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public long countAvailableSeats(Trip trip) {
        long activeTickets = ticketRepository.countByTrip_IdAndCancelledAtIsNull(trip.getId());
        return Math.max(0L, trip.getBus().getSeats() - activeTickets);
    }
}
