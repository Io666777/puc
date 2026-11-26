package com.example.demo.controller;

import com.example.demo.service.PassengerXmlImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PassengerXmlController {

    private final PassengerXmlImportService xmlImportService;

    public PassengerXmlController(PassengerXmlImportService xmlImportService) {
        this.xmlImportService = xmlImportService;
    }

    @PostMapping(path = "/passengers/import", consumes = MediaType.APPLICATION_XML_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PassengerController.PassengerResponse importPassenger(@RequestBody byte[] xml) {
        return new PassengerController.PassengerResponse(xmlImportService.importPassenger(xml).getId());
    }
}
