package com.technokratos.agona.service;

import com.technokratos.agona.client.WeatherClient;
import com.technokratos.agona.dtos.request.AirportCreatedMessageRequest;
import com.technokratos.agona.dtos.request.WeatherRequest;
import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.mapper.DailySummaryMapper;
import com.technokratos.agona.mapper.WeatherForecastMapper;
import com.technokratos.agona.model.DailySummary;
import com.technokratos.agona.model.WeatherForecast;
import com.technokratos.agona.repository.CityWeatherRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class WeatherService {

    private final WeatherClient weatherClient;
    private final CityWeatherRepository cityWeatherRepository;
    private final WeatherForecastMapper weatherForecastMapper;
    private final DailySummaryMapper dailySummaryMapper;

    public WeatherService(WeatherClient weatherClient, CityWeatherRepository cityWeatherRepository, WeatherForecastMapper weatherForecastMapper, DailySummaryMapper dailySummaryMapper) {
        this.weatherClient = weatherClient;
        this.cityWeatherRepository = cityWeatherRepository;
        this.weatherForecastMapper = weatherForecastMapper;
        this.dailySummaryMapper = dailySummaryMapper;
    }

    public WeatherResponse getWeather(WeatherRequest weatherRequest) {
        WeatherForecast weatherForecast = cityWeatherRepository.findByCity(weatherRequest.getCity()).orElse(null);
        if  (weatherForecast != null) {
            for (DailySummary d: weatherForecast.getDays()) {
                if (d.getDate().equals(weatherRequest.getDate())) {
                    WeatherResponse weatherResponse = dailySummaryMapper.toWeatherResponse(d);
                    weatherResponse.setUpdatedAt(weatherForecast.getUpdatedAt());
                    return dailySummaryMapper.toWeatherResponse(d);
                }
            }
        }
        return null;
    }


    public void saveWeather(AirportCreatedMessageRequest airportCreatedMessageRequest) {
        String city = airportCreatedMessageRequest.getCity();
        if (cityWeatherRepository.findByCity(city).isEmpty()) {
            WeatherForecastResponse weatherForecastResponse = weatherClient.getWeather(city).orElse(null);
            if  (weatherForecastResponse != null) {
                WeatherForecast weatherForecast = weatherForecastMapper.toWeatherForecast(weatherForecastResponse);
                weatherForecast.setId(UUID.randomUUID().toString());
                weatherForecast.setUpdatedAt(Instant.now());
                cityWeatherRepository.save(weatherForecast);
            }
        }
    }

    public void updateWeather() {
        List<String> cities = new ArrayList<>();
        cityWeatherRepository.findAll().forEach(c -> cities.add(c.getCity()));
        for (String city : cities) {
            WeatherForecastResponse weatherForecastResponse = weatherClient.getWeather(city).orElse(null);
            if (weatherForecastResponse != null) {
                WeatherForecast weatherForecast = weatherForecastMapper.toWeatherForecast(weatherForecastResponse);
                weatherForecast.setUpdatedAt(Instant.now());
                cityWeatherRepository.save(weatherForecast);
            }
        }
    }
}
