package com.technokratos.agona.service;


import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.exception.CabbieNotFoundException;
import com.technokratos.agona.mapper.CabbieMapper;
import com.technokratos.agona.mapper.CarMapper;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.repository.CabbieRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CabbieService {

    private final CabbieRepository cabbieRepository;
    private final CabbieMapper cabbieMapper;
    private final CarMapper carMapper;

    public CabbieService(CabbieRepository cabbieRepository, CabbieMapper cabbieMapper, CarMapper carMapper) {
        this.cabbieRepository = cabbieRepository;
        this.cabbieMapper = cabbieMapper;
        this.carMapper = carMapper;
    }

    public CabbieResponse save(CabbieRequest cabbieRequest) {
        if (cabbieRequest.getAccountId() == null) {
            throw new IllegalArgumentException("Account ID is required");
        }
        if (cabbieRepository.findById(UUID.fromString(cabbieRequest.getAccountId())).isPresent()) {
            throw new IllegalArgumentException("Account ID is already exists");
        }
        Cabbie cabbie = cabbieMapper.toCabbie(cabbieRequest);
        cabbie.setCreatedAt(Instant.now());
        return cabbieMapper.toCabbieResponse(cabbieRepository.save(cabbie));
    }

    @CacheEvict(value = "cabbies",key = "#accountId")
    public CabbieResponse update(UUID accountId,CabbieRequest cabbieRequest) {
        Cabbie cabbie = findById(accountId);
        cabbie.setFirstName(cabbieRequest.getFirstName());
        cabbie.setLastName(cabbieRequest.getLastName());
        cabbie.setMiddleName(cabbieRequest.getMiddleName());
        cabbie.setPhone(cabbieRequest.getPhone());
        cabbie.setPrice(cabbieRequest.getPrice());
        return cabbieMapper.toCabbieResponse(cabbieRepository.save(cabbie));
    }

    @Transactional(readOnly = true)
    public Cabbie findById(UUID accountId) {
        return cabbieRepository.findById(accountId).orElseThrow(() -> new CabbieNotFoundException("Cabbie not found"));
    }

    @Transactional(readOnly = true)
    public Cabbie findByIdWithHours(UUID accountId) {
        return cabbieRepository.findByIdWithHours(accountId).orElseThrow(() -> new CabbieNotFoundException("Cabbie not found"));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "cabbies",key = "#accountId")
    public CabbieResponse findByIdWithCar(UUID accountId) {
        return cabbieMapper.toCabbieResponse(findById(accountId));
    }

    @CacheEvict(value = "cabbies",key = "#accountId")
    public void addCar(UUID accountId, CarRequest carRequest) {
        Cabbie cabbie = findById(accountId);
        Car car = carMapper.toCar(carRequest);
        car.setCabbie(cabbie);
        car.setCreatedAt(Instant.now());
        cabbie.setCar(car);
    }

    @Transactional
    @CacheEvict(value = "cabbies",key = "#accountId")
    public void deleteCar(UUID accountId) {
        Cabbie cabbie = findById(accountId);
        cabbie.setCar(null);
    }

}

