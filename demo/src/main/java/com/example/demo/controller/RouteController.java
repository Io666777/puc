package com.example.demo.controller;

import com.example.demo.entity.Bus;
import com.example.demo.entity.Route;
import com.example.demo.repository.RouteRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.demo.entity.Trip;
import com.example.demo.repository.TripRepository;
import com.example.demo.service.TripAvailabilityService;
import org.springframework.web.bind.annotation.PathVariable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class RouteController {

    private final RouteRepository routeRepository;
    private final TripRepository tripRepository;
    private final TripAvailabilityService availabilityService;

    public RouteController(RouteRepository routeRepository, TripRepository tripRepository,
                           TripAvailabilityService availabilityService) {
        this.routeRepository = routeRepository;
        this.tripRepository = tripRepository;
        this.availabilityService = availabilityService;
    }

    @GetMapping("/routes")
    public List<Route> listRoutes() {
        return routeRepository.findAll();
    }
    
    @GetMapping("/routes/{routeId}/trips")
    public List<TripResponse> listTrips(
            @PathVariable("routeId") Integer routeId,
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Trip> trips;
        if (date == null) {
            trips = tripRepository.findByRoute_IdOrderByDepartureAtAsc(routeId);
        } else {
            trips = tripRepository
                    .findByRoute_IdAndDepartureAtGreaterThanEqualAndDepartureAtLessThanOrderByDepartureAtAsc(
                            routeId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        }

        return trips.stream()
                .map(trip -> new TripResponse(
                        trip.getId(), trip.getBus(), trip.getRoute(), trip.getDepartureAt(),
                        availabilityService.countAvailableSeats(trip)))
                .toList();
    }

    public record TripResponse(
            Integer id, Bus bus, Route route, LocalDateTime departureAt, long availableSeats) {
    }
}
