package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.PassengerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @PostMapping("/passengers")
    @ResponseStatus(HttpStatus.CREATED)
    public PassengerResponse register(@RequestBody RegisterPassengerRequest request) {
        User passenger = passengerService.register(
                request.name(), request.patronymic(), request.surname(), request.telephoneNum(),
                request.passportSeries(), request.passportNumber(), request.residentCityId());
        return new PassengerResponse(passenger.getId());
    }

    public record RegisterPassengerRequest(String name, String patronymic, String surname, String telephoneNum,
                                           String passportSeries, String passportNumber, Integer residentCityId) {
    }

    public record PassengerResponse(Integer userId) {
    }
}
