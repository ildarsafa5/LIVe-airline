package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.SeatSelectionRequest;
import com.technokratos.agona.dtos.response.TicketResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Tickets", description = "Ticket seat management API")
@RequestMapping("/api/tickets")
public interface TicketApi {

    @Operation(summary = "Select seat for ticket")
    @ApiResponse(responseCode = "200", description = "Seat selected")
    @ApiResponse(responseCode = "404", description = "Ticket or seat not found")
    @ApiResponse(responseCode = "409", description = "Seat unavailable or wrong class / booking not modifiable")
    @PostMapping("/{ticketId}/seat")
    ResponseEntity<TicketResponse> selectSeat(@PathVariable UUID ticketId,
                                               @RequestBody @Valid SeatSelectionRequest request);

    @Operation(summary = "Deselect seat for ticket")
    @ApiResponse(responseCode = "200", description = "Seat deselected")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @ApiResponse(responseCode = "409", description = "Booking not modifiable")
    @DeleteMapping("/{ticketId}/seat")
    ResponseEntity<TicketResponse> deselectSeat(@PathVariable UUID ticketId);
}
