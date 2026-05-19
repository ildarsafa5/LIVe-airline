package com.technokratos.agona.api;


import com.technokratos.agona.dtos.response.WeatherResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@RequestMapping("/api/weather")
public interface WeatherApi {

    @GetMapping
    ResponseEntity<WeatherResponse> getWeather(@RequestParam String city, @RequestParam LocalDate date);
}
