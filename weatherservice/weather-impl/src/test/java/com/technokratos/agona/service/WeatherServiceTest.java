package com.technokratos.agona.service;

import com.technokratos.agona.client.WeatherClient;
import com.technokratos.agona.dtos.events.AirportCreatedEvent;
import com.technokratos.agona.dtos.response.WeatherForecastResponse;
import com.technokratos.agona.dtos.response.WeatherResponse;
import com.technokratos.agona.mapper.DailySummaryMapper;
import com.technokratos.agona.mapper.WeatherForecastMapper;
import com.technokratos.agona.model.DailySummary;
import com.technokratos.agona.model.WeatherForecast;
import com.technokratos.agona.repository.CityWeatherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    private WeatherClient weatherClient;
    @Mock
    private CityWeatherRepository cityWeatherRepository;
    @Mock
    private WeatherForecastMapper weatherForecastMapper;
    @Mock
    private DailySummaryMapper dailySummaryMapper;

    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        weatherService = new WeatherService(weatherClient, cityWeatherRepository, weatherForecastMapper, dailySummaryMapper);
    }

    @Test
    void getWeatherReturnsMatchedDayWithForecastUpdatedAt() {
        LocalDate date = LocalDate.now().plusDays(1);
        Instant updatedAt = Instant.now();
        DailySummary summary = new DailySummary();
        summary.setDate(date);
        WeatherForecast forecast = new WeatherForecast();
        forecast.setCity("Kazan");
        forecast.setUpdatedAt(updatedAt);
        forecast.setDays(List.of(summary));
        WeatherResponse mapped = new WeatherResponse();
        mapped.setTemp(20.0);
        when(cityWeatherRepository.findByCity("Kazan")).thenReturn(Optional.of(forecast));
        when(dailySummaryMapper.toWeatherResponse(summary)).thenReturn(mapped);

        WeatherResponse response = weatherService.getWeather("Kazan", date);

        assertThat(response).isNotNull();
        assertThat(response.getTemp()).isEqualTo(20.0);
        assertThat(response.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void saveWeatherDoesNotCallExternalClientWhenCityAlreadyExists() {
        when(cityWeatherRepository.findByCity("Kazan")).thenReturn(Optional.of(new WeatherForecast()));

        weatherService.saveWeather(AirportCreatedEvent.builder().city("Kazan").build());

        verifyNoInteractions(weatherClient);
        verify(cityWeatherRepository, never()).save(any());
    }

    @Test
    void saveWeatherPersistsForecastWhenExternalClientReturnsData() {
        WeatherForecastResponse external = new WeatherForecastResponse();
        WeatherForecast mapped = new WeatherForecast();
        mapped.setCity("Kazan");
        when(cityWeatherRepository.findByCity("Kazan")).thenReturn(Optional.empty());
        when(weatherClient.getWeather("Kazan")).thenReturn(Optional.of(external));
        when(weatherForecastMapper.toWeatherForecast(external)).thenReturn(mapped);

        weatherService.saveWeather(AirportCreatedEvent.builder().city("Kazan").build());

        assertThat(mapped.getId()).isNotBlank();
        assertThat(mapped.getUpdatedAt()).isNotNull();
        verify(cityWeatherRepository).save(mapped);
    }

    @Test
    void updateWeatherRefreshesEveryStoredCity() {
        WeatherForecast kazan = new WeatherForecast();
        kazan.setCity("Kazan");
        WeatherForecast moscow = new WeatherForecast();
        moscow.setCity("Moscow");
        WeatherForecastResponse response = new WeatherForecastResponse();
        WeatherForecast mapped = new WeatherForecast();
        when(cityWeatherRepository.findAll()).thenReturn(List.of(kazan, moscow));
        when(weatherClient.getWeather(anyString())).thenReturn(Optional.of(response));
        when(weatherForecastMapper.toWeatherForecast(response)).thenReturn(mapped);

        weatherService.updateWeather();

        verify(weatherClient).getWeather("Kazan");
        verify(weatherClient).getWeather("Moscow");
        verify(cityWeatherRepository, times(2)).save(mapped);
    }
}
