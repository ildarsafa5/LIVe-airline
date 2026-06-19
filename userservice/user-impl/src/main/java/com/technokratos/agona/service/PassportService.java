package com.technokratos.agona.service;

import com.technokratos.agona.model.Passport;
import com.technokratos.agona.repository.PassportRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PassportService {

    private final PassportRepository passportRepository;

    public PassportService(PassportRepository passportRepository) {
        this.passportRepository = passportRepository;
    }

    public Passport save(Passport passport) {
        passport.setCreatedAt(Instant.now());
        return passportRepository.save(passport);
    }

    public void delete(UUID id) {
        passportRepository.deleteById(id);
    }

    public Passport update(Passport target, Passport source) {
        target.setSeries(source.getSeries());
        target.setNumber(source.getNumber());
        target.setDateOfIssue(source.getDateOfIssue());
        target.setUpdatedAt(Instant.now());
        return target;
    }
}
