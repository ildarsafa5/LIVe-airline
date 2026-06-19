package com.technokratos.agona.service;

import com.technokratos.agona.model.TravelPassport;
import com.technokratos.agona.repository.TravelPassportRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TravelPassportService {

    private TravelPassportRepository travelPassportRepository;

    public TravelPassportService(TravelPassportRepository travelPassportRepository) {
        this.travelPassportRepository = travelPassportRepository;
    }

    public void delete(UUID id) {
        travelPassportRepository.deleteById(id);
    }

    public TravelPassport save(TravelPassport travelPassport) {
        travelPassport.setCreatedAt(Instant.now());
        return travelPassportRepository.save(travelPassport);
    }

    public TravelPassport update(TravelPassport target,TravelPassport source) {
        target.setSeries(source.getSeries());
        target.setNumber(source.getNumber());
        target.setDateOfIssue(source.getDateOfIssue());
        target.setDateOfExpiry(source.getDateOfExpiry());
        target.setUpdatedAt(Instant.now());
        return target;
    }
}
