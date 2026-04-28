package com.technokratos.agona.repository;


import com.technokratos.agona.model.WeatherForecast;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface CityWeatherRepository extends CrudRepository<WeatherForecast,Integer> {
    Optional<WeatherForecast> findByCity(String city);
}
