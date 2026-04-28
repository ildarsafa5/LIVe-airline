package com.technokratos.agona.client;

import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Component
public class WeatherClient {
    private final String visualCrossingURL;
    private final RestTemplate restTemplate;
    private final String visualCrossingApiKey;

    public WeatherClient(@Value("${visual-crossing.api-key}")String visualCrossingApiKey,
                         @Value("${visual-crossing.url}")String visualCrossingURL,
                         RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.visualCrossingURL = visualCrossingURL;
        this.visualCrossingApiKey = visualCrossingApiKey;
    }

    public Optional<WeatherForecastResponse> getWeather(String city) {
        String url = String.format("%s/{city}/next14days?unitGroup=metric&lang=ru&key={key}",visualCrossingURL);
        ResponseEntity<WeatherForecastResponse> response = restTemplate.getForEntity(url, WeatherForecastResponse.class,city,visualCrossingApiKey);
        if (response.getStatusCode().is2xxSuccessful()) {
            return Optional.of(response.getBody());
        } else {
            return Optional.empty();
        }
    }
}
