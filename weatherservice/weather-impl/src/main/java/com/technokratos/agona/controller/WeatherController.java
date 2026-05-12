package com.technokratos.agona.controller;

import com.technokratos.agona.api.WeatherApi;
import com.technokratos.agona.dtos.request.WeatherRequest;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class WeatherController implements WeatherApi {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    public ResponseEntity<WeatherResponse> getWeather(WeatherRequest weatherRequest) {
        return ResponseEntity.ok(weatherService.getWeather(weatherRequest));
    }
}
