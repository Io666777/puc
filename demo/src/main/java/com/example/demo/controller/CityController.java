package com.example.demo.controller;

import com.example.demo.entity.City;
import com.example.demo.repository.CityRepository;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CityController {

    private final CityRepository cityRepository;

    public CityController(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    @GetMapping("/cities")
    public List<City> listCities() {
        return cityRepository.findAll();
    }
}