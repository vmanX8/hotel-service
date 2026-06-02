package com.vmanx.hotelreservation.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public String healthCheck(@RequestParam(value = "name", defaultValue = "World") String name) {
        return String.format("Hello, %s! The Hotel Reservation System is healthy.", name);
    }

}
