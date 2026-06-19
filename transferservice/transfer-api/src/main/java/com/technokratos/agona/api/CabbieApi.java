package com.technokratos.agona.api;


import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.CarRequest;
import com.technokratos.agona.dtos.request.WorkingHoursRequest;
import com.technokratos.agona.dtos.response.CabbieResponse;
import com.technokratos.agona.dtos.response.WorkingHoursResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Cabbie", description = "Cabbie self-service: profile, car and working hours")
@RequestMapping("/api/cabbie")
public interface CabbieApi {

    @Operation(summary = "Update my cabbie profile", description = "Change name, phone, city or price of the current cabbie")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @ApiResponse(responseCode = "404", description = "Cabbie profile not found")
    @PutMapping
    ResponseEntity<CabbieResponse> update(@Valid @RequestBody CabbieRequest cabbieRequest);

    @Operation(summary = "Get my cabbie profile")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @ApiResponse(responseCode = "404", description = "Cabbie profile not found")
    @GetMapping
    ResponseEntity<CabbieResponse> getMe();

    @Operation(summary = "Register my car", description = "Attach a car to the current cabbie. One cabbie can have only one car")
    @ApiResponse(responseCode = "200", description = "Car registered")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @ApiResponse(responseCode = "409", description = "Cabbie already has a car or plate number is taken")
    @PostMapping("/car")
    ResponseEntity<Void> addCar(@Valid @RequestBody CarRequest carRequest);

    @Operation(summary = "Delete my car")
    @ApiResponse(responseCode = "200", description = "Car deleted")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @ApiResponse(responseCode = "404", description = "Car not found")
    @DeleteMapping("/car")
    ResponseEntity<Void> deleteMyCar();

    @Operation(summary = "Add working hours for a day", description = "Add a working schedule entry for one day of week")
    @ApiResponse(responseCode = "200", description = "Working hours added")
    @ApiResponse(responseCode = "400", description = "Invalid request body or end time not after start time")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @ApiResponse(responseCode = "409", description = "Working hours for this day already exist")
    @PostMapping("/working-hours")
    ResponseEntity<Void> addWorkingHours(@Valid @RequestBody WorkingHoursRequest workingHoursRequest);

    @Operation(summary = "Delete working hours entry")
    @ApiResponse(responseCode = "200", description = "Working hours deleted")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE or not the owner of this entry")
    @ApiResponse(responseCode = "404", description = "Working hours entry not found")
    @DeleteMapping("/working-hours/{id}")
    ResponseEntity<Void> deleteMyWorkingHours(@PathVariable UUID id);

    @Operation(summary = "Get my working hours", description = "Return all working hours of the current cabbie")
    @ApiResponse(responseCode = "200", description = "List of working hours")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not a CABBIE")
    @GetMapping("/working-hours")
    ResponseEntity<List<WorkingHoursResponse>> getMyWorkingHours();
}
