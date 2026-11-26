package com.example.demo.controller;

import com.example.demo.entity.Bus;
import com.example.demo.entity.City;
import com.example.demo.entity.Route;
import com.example.demo.entity.Trip;
import com.example.demo.repository.BusRepository;
import com.example.demo.repository.CityRepository;
import com.example.demo.repository.RouteRepository;
import com.example.demo.repository.TripRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ScheduleController {

    private final CityRepository cities;
    private final RouteRepository routes;
    private final BusRepository buses;
    private final TripRepository trips;

    public ScheduleController(CityRepository cities, RouteRepository routes,
                              BusRepository buses, TripRepository trips) {
        this.cities = cities;
        this.routes = routes;
        this.buses = buses;
        this.trips = trips;
    }

    @GetMapping("/buses")
    public List<Bus> listBuses() {
        return buses.findAll();
    }

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    public Route createRoute(@RequestBody CreateRouteRequest request) {
        if (request.startCityId() == null || request.endCityId() == null
                || request.startCityId().equals(request.endCityId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите два разных города");
        }
        City start = findCity(request.startCityId());
        City end = findCity(request.endCityId());
        try {
            return routes.save(new Route(start, end));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Маршрут уже существует или данные городов изменились", exception);
        }
    }

    @PostMapping("/routes/{routeId}/trips")
    @ResponseStatus(HttpStatus.CREATED)
    public Trip createTrip(@PathVariable("routeId") Integer routeId, @RequestBody CreateTripRequest request) {
        if (request.busId() == null || request.departureAt() == null
                || !request.departureAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Выберите автобус и будущее время отправления");
        }
        Route route = routes.findById(routeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Маршрут не найден"));
        Bus bus = buses.findById(request.busId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Автобус не найден"));
        return trips.save(new Trip(route, bus, request.departureAt()));
    }

    private City findCity(Integer id) {
        return cities.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Город не найден"));
    }

    public record CreateRouteRequest(Integer startCityId, Integer endCityId) {
    }

    public record CreateTripRequest(Integer busId, LocalDateTime departureAt) {
    }
}
