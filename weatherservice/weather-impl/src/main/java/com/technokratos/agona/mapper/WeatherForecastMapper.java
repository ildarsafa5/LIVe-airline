package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import com.technokratos.agona.model.WeatherForecast;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WeatherForecastMapper {

    WeatherForecast toWeatherForecast(WeatherForecastResponse weatherForecastResponse);
}
