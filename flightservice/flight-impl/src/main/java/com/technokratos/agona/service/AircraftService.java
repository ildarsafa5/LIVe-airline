package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.AircraftRequest;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.exception.AircraftNotFoundException;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.model.Aircraft;
import com.technokratos.agona.model.AircraftSeat;
import com.technokratos.agona.repository.AircraftRepository;
import com.technokratos.agona.repository.AircraftSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AircraftService {

    private final AircraftRepository aircraftRepository;
    private final AircraftSeatRepository aircraftSeatRepository;

    @Cacheable(value = "aircrafts", key = "#id")
    public Aircraft getById(UUID id) {
        return aircraftRepository.findById(id)
                .orElseThrow(() -> new AircraftNotFoundException(id.toString()));
    }

    @Cacheable(value = "aircrafts")
    public List<Aircraft> getAll() {
        return aircraftRepository.findAll();
    }

    @Transactional
    @CacheEvict(value = "aircrafts", allEntries = true)
    public Aircraft create(AircraftRequest request) {
        validateSeatConfiguration(request);
        Aircraft aircraft = Aircraft.builder()
                .model(request.getModel())
                .economySeats(request.getEconomyRows() * request.getSeatsLettersRow().length())
                .businessSeats(request.getBusinessRows() * request.getSeatsLettersRow().length())
                .build();
        aircraftRepository.save(aircraft);
        List<AircraftSeat> seats = buildSeats(request, aircraft);
        aircraftSeatRepository.saveAll(seats);
        return aircraft;
    }


    @Transactional
    @CacheEvict(value = "aircrafts", allEntries = true)
    public void delete(UUID id) {
        if (!aircraftRepository.existsById(id)) {
            throw new AircraftNotFoundException(id.toString());
        }
        aircraftRepository.deleteById(id);
    }

    private static List<AircraftSeat> buildSeats(AircraftRequest request, Aircraft aircraft) {
        List<AircraftSeat> seats = new ArrayList<>();
        int row = 1;
        for (int i = 0; i < request.getBusinessRows(); i++, row++) {
            for (char letter: request.getSeatsLettersRow().toCharArray()) {
                AircraftSeat seat = AircraftSeat.builder()
                        .aircraft(aircraft)
                        .seatClass(SeatClass.BUSINESS)
                        .seatNumber(String.format("%d%c", row, letter))
                        .extraPrice(request.getBusinessExtraPrice())
                        .build();
                seats.add(seat);
            }
        }
        for (int i = 0; i < request.getEconomyRows(); i++, row++) {
            for (char letter: request.getSeatsLettersRow().toCharArray()) {
                AircraftSeat seat = AircraftSeat.builder()
                        .aircraft(aircraft)
                        .seatClass(SeatClass.ECONOMY)
                        .seatNumber(String.format("%d%c", row, letter))
                        .extraPrice(request.getEconomyExtraPrice())
                        .build();
                seats.add(seat);
            }
        }
        return seats;
    }

    private void validateSeatConfiguration(AircraftRequest request) {
        int totalRows = request.getBusinessRows() + request.getEconomyRows();
        if (totalRows == 0) {
            throw new ValidationException("Aircraft must have at least one row");
        }
    }

}
