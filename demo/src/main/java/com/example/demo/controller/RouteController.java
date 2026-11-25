package com.example.demo.controller;

import com.example.demo.entity.Route;
import com.example.demo.repository.RouteRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RouteController {

    private final RouteRepository routeRepository;

    public RouteController(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @GetMapping("/routes")
    public List<Route> listRoutes() {
        return routeRepository.findAll();
    }
}