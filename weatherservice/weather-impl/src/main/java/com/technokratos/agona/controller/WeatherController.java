package com.technokratos.agona.controller;

import com.technokratos.agona.dtos.request.WeatherRequest;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/airport")
    public ResponseEntity<WeatherResponse> airport(@ModelAttribute WeatherRequest weatherRequest) {
        return ResponseEntity.ok(weatherService.getWeather(weatherRequest));
    }
}
