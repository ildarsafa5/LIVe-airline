package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.DailySummaryResponse;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.model.DailySummary;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DailySummaryMapper {

    DailySummary toDailySummary(DailySummaryResponse dailySummaryResponse);

    WeatherResponse toWeatherResponse(DailySummary dailySummary);
}
