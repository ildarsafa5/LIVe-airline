package com.technokratos.agona.job;

import com.technokratos.agona.service.WeatherService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UpdateWeatherJob {

    private final WeatherService weatherService;

    public UpdateWeatherJob(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Scheduled(cron = "${weather.cron}")
    public void updateWeather() {
        weatherService.updateWeather();
    }
}
