package com.technokratos.agona.api;


import com.technokratos.agona.dtos.request.WeatherRequest;
import com.technokratos.agona.dtos.response.WeatherResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/weather")
public interface WeatherApi {

    @GetMapping
    ResponseEntity<WeatherResponse> getWeather(@RequestBody WeatherRequest weatherRequest);
}
