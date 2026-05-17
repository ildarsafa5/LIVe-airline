package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.AirportCreatedEvent;
import com.technokratos.agona.dtos.request.AirportRequest;
import com.technokratos.agona.exception.AirportAlreadyExistsException;
import com.technokratos.agona.exception.AirportNotFoundException;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Airport;
import com.technokratos.agona.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AirportService {

    private final AirportRepository airportRepository;
    private final KafkaTopicsProperties kafkaTopics;
    private final OutboxWriter outboxWriter;

    @Cacheable(value = "airports")
    public List<Airport> getAll(){
        return airportRepository.findAll();
    }

    @Cacheable(value = "airports", key = "#id")
    public Airport getById(UUID id){
        return airportRepository.findById(id)
                .orElseThrow(() -> new AirportNotFoundException(id.toString()));
    }

    public Airport getByCode(String code) {
        return airportRepository.findByCode(code)
                .orElseThrow(() -> new AirportNotFoundException(code));
    }

    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public Airport create(AirportRequest request) {
        validateTimezone(request.getTimezone());
        if (airportRepository.existsByCode(request.getCode())) {
            throw new AirportAlreadyExistsException(request.getCode());
        }
        Airport airport = Airport.builder()
                .code(request.getCode().toUpperCase())
                .city(request.getCity())
                .cityEn(request.getCityEn())
                .timezone(request.getTimezone())
                .build();

        Airport saved = airportRepository.save(airport);

        AirportCreatedEvent event = AirportCreatedEvent.builder()
                        .city(saved.getCityEn())
                        .build();

        outboxWriter.write(
                kafkaTopics.getAirportCreated(),
                "airport",
                saved.getId().toString(),
                saved.getCode(),
                event
        );

        return airport;
    }

    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public Airport update(UUID id, AirportRequest request) {
        Airport airport = getById(id);
        validateTimezone(request.getTimezone());
        airport.setCity(request.getCity());
        airport.setCityEn(request.getCityEn());
        airport.setTimezone(request.getTimezone());
        return airport;
    }

    @Transactional
    @CacheEvict(value = "airports", allEntries = true)
    public void delete(UUID id) {
        if (!airportRepository.existsById(id)) {
            throw new AirportNotFoundException(id.toString());
        }
        airportRepository.deleteById(id);
    }

    private void validateTimezone(String timezone) {
        try {
            ZoneId.of(timezone);
        } catch (DateTimeException e) {
            throw new ValidationException(String.format("Invalid timezone: %s", timezone));
        }
    }
}
