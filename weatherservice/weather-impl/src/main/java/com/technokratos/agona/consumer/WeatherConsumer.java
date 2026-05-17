package com.technokratos.agona.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.AirportCreatedEvent;
import com.technokratos.agona.dtos.request.AirportCreatedMessageRequest;
import com.technokratos.agona.service.WeatherService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class WeatherConsumer {

    private final WeatherService weatherService;
    private final ObjectMapper objectMapper;

    public  WeatherConsumer(WeatherService weatherService,ObjectMapper objectMapper) {
        this.weatherService = weatherService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "airport-created",groupId = "weather-service-group")
    public void consume(String message, Acknowledgment ack) throws JsonProcessingException {
        AirportCreatedEvent request = objectMapper.readValue(message,AirportCreatedEvent.class);
        weatherService.saveWeather(request);
        ack.acknowledge();
    }
}
