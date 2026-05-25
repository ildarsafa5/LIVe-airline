package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import com.technokratos.agona.model.WeatherForecast;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring",uses = DailySummaryMapper.class)
public interface WeatherForecastMapper {

    @Mapping(source = "resolvedAddress",target = "city")
    WeatherForecast toWeatherForecast(WeatherForecastResponse weatherForecastResponse);
}
