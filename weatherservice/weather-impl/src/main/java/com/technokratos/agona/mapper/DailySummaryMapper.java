package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.DailySummaryResponse;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.model.DailySummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DailySummaryMapper {

    @Mapping(source = "datetime",target = "date")
    DailySummary toDailySummary(DailySummaryResponse dailySummaryResponse);

    WeatherResponse toWeatherResponse(DailySummary dailySummary);
}
