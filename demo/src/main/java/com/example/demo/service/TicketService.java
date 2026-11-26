package com.example.demo.service;

import com.example.demo.entity.Ticket;
import com.example.demo.entity.Trip;
import com.example.demo.entity.User;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.TripRepository;
import com.example.demo.repository.UserRepository;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TicketService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final TripAvailabilityService availabilityService;

    public TicketService(
            TripRepository tripRepository,
            UserRepository userRepository,
            TicketRepository ticketRepository,
            TripAvailabilityService availabilityService) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.availabilityService = availabilityService;
    }

    @Transactional
    public Ticket bookTicket(Integer tripId, Integer userId) {
        Trip trip = tripRepository.findOneById(tripId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Рейс не найден"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Пассажир не найден"));

        if (availabilityService.countAvailableSeats(trip) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "На рейсе нет свободных мест");
        }

        return ticketRepository.save(new Ticket(trip, user));
    }

    @Transactional
    public void cancelTicket(Integer ticketId) {
        Ticket ticket = ticketRepository.findOneById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Билет не найден"));

        ticket.cancel(LocalDateTime.now());
    }
}