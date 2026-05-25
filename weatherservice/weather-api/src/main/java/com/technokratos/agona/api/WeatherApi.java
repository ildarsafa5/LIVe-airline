package com.technokratos.agona.api;


import com.technokratos.agona.dtos.response.WeatherResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Tag(name = "Weather", description = "Weather forecast service")
@RequestMapping("/api/weather")
public interface WeatherApi {

    @Operation(summary = "Get weather forecast", description = "Return forecast for a given city and date")
    @ApiResponse(responseCode = "200", description = "Forecast returned")
    @ApiResponse(responseCode = "400", description = "Missing or invalid 'city' / 'date' parameter")
    @ApiResponse(responseCode = "404", description = "City not found")
    @ApiResponse(responseCode = "503", description = "External weather provider unavailable")
    @GetMapping
    ResponseEntity<WeatherResponse> getWeather(@RequestParam String city, @RequestParam LocalDate date);
}
