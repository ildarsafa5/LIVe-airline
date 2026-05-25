package com.technokratos.agona.controller;

import com.technokratos.agona.api.CabbieApi;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import com.technokratos.agona.service.CabbieService;
import com.technokratos.agona.service.WorkingHoursService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;


@RestController
public class CabbieController implements CabbieApi {

    private final WorkingHoursService workingHoursService;
    private final CabbieService cabbieService;

    public CabbieController(CabbieService cabbieService,WorkingHoursService workingHoursService) {
        this.cabbieService = cabbieService;
        this.workingHoursService = workingHoursService;
    }

    public ResponseEntity<CabbieResponse> update(@RequestBody CabbieRequest cabbieRequest) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(cabbieService.update(UUID.fromString(userDetails.getUsername()),cabbieRequest));
    }

    public ResponseEntity<CabbieResponse> getMe(){
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(cabbieService.findByIdWithCar(UUID.fromString(userDetails.getUsername())));
    }

    public ResponseEntity<Void> addCar(@RequestBody CarRequest carRequest) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        cabbieService.addCar(UUID.fromString(userDetails.getUsername()),carRequest);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> deleteMyCar() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        cabbieService.deleteCar(UUID.fromString(userDetails.getUsername()));
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> addWorkingHours(@RequestBody WorkingHoursRequest workingHoursRequest) {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        workingHoursService.addWorkingHours(UUID.fromString(userDetails.getUsername()),workingHoursRequest);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> deleteMyWorkingHours(@PathVariable UUID id) {
        workingHoursService.deleteById(id);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<List<WorkingHoursResponse>> getMyWorkingHours() {
        AccountUserDetails userDetails = (AccountUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(workingHoursService.getWorkingHoursByCabbieId(UUID.fromString(userDetails.getUsername())));
    }

}
