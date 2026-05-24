package com.technokratos.agona.api;


import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/cabbie")
public interface CabbieApi {

    @PutMapping
    ResponseEntity<CabbieResponse> update(@Valid @RequestBody CabbieRequest cabbieRequest);

    @GetMapping
    ResponseEntity<CabbieResponse> getMe();

    @PostMapping("/car")
    ResponseEntity<Void> addCar(@Valid @RequestBody CarRequest carRequest);

    @DeleteMapping("/car")
    ResponseEntity<Void> deleteMyCar();

    @PostMapping("/working-hours")
    ResponseEntity<Void> addWorkingHours(@Valid @RequestBody WorkingHoursRequest workingHoursRequest);

    @DeleteMapping("/working-hours/{id}")
    ResponseEntity<Void> deleteMyWorkingHours(@PathVariable UUID id);

    @GetMapping("/working-hours")
    ResponseEntity<List<WorkingHoursResponse>> getMyWorkingHours();
}
