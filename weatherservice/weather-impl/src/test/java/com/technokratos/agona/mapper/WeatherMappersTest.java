package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.DailySummaryResponse;
import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.model.DailySummary;
import com.technokratos.agona.model.WeatherForecast;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherMappersTest {

    private final DailySummaryMapper dailyMapper = new DailySummaryMapperImpl();
    private final WeatherForecastMapper forecastMapper = buildForecastMapper();

    private WeatherForecastMapper buildForecastMapper() {
        WeatherForecastMapperImpl impl = new WeatherForecastMapperImpl();
        ReflectionTestUtils.setField(impl, "dailySummaryMapper", dailyMapper);
        return impl;
    }

    @Test
    void dailyMapper_datetimeStringToDate() {
        DailySummaryResponse dto = new DailySummaryResponse();
        dto.setDatetime("2026-06-15");
        dto.setTemp(20.5);
        dto.setFeelslike(18.0);
        dto.setPressure(1010.0);
        dto.setConditions("Sunny");

        DailySummary ds = dailyMapper.toDailySummary(dto);
        assertThat(ds.getDate()).isEqualTo(LocalDate.of(2026, 6, 15));
        assertThat(ds.getTemp()).isEqualTo(20.5);
        assertThat(ds.getConditions()).isEqualTo("Sunny");
    }

    @Test
    void dailyMapper_toWeatherResponse() {
        DailySummary ds = new DailySummary();
        ds.setTemp(25.0);
        ds.setFeelslike(27.0);
        ds.setPressure(1005.0);
        ds.setConditions("Cloudy");

        WeatherResponse r = dailyMapper.toWeatherResponse(ds);
        assertThat(r.getTemp()).isEqualTo(25.0);
        assertThat(r.getConditions()).isEqualTo("Cloudy");
    }

    @Test
    void dailyMapper_nulls() {
        assertThat(dailyMapper.toDailySummary(null)).isNull();
        assertThat(dailyMapper.toWeatherResponse(null)).isNull();
    }

    @Test
    void forecastMapper_mapsCityFromResolvedAddressAndNestedDays() {
        DailySummaryResponse day = new DailySummaryResponse();
        day.setDatetime("2026-07-01");
        day.setTemp(30.0);
        WeatherForecastResponse src = new WeatherForecastResponse();
        src.setResolvedAddress("Kazan");
        src.setTimezone("Europe/Moscow");
        src.setDays(List.of(day));

        WeatherForecast wf = forecastMapper.toWeatherForecast(src);
        assertThat(wf.getCity()).isEqualTo("Kazan");
        assertThat(wf.getDays()).hasSize(1);
        assertThat(wf.getDays().get(0).getDate()).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(wf.getDays().get(0).getTemp()).isEqualTo(30.0);
    }

    @Test
    void forecastMapper_nulls() {
        assertThat(forecastMapper.toWeatherForecast(null)).isNull();
    }
}
