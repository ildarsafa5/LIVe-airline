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

    @Operation(summary = "Select seat for ticket", description = "Pick a seat on the flight for the ticket. Allowed only to the ticket's owner while the booking is modifiable")
    @ApiResponse(responseCode = "200", description = "Seat selected")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not the owner of this ticket")
    @ApiResponse(responseCode = "404", description = "Ticket or seat not found")
    @ApiResponse(responseCode = "409", description = "Seat unavailable, wrong seat class or booking is not modifiable")
    @PostMapping("/{ticketId}/seat")
    ResponseEntity<TicketResponse> selectSeat(@PathVariable UUID ticketId,
                                              @RequestBody @Valid SeatSelectionRequest request);

    @Operation(summary = "Deselect seat for ticket", description = "Release the seat currently picked for the ticket")
    @ApiResponse(responseCode = "200", description = "Seat deselected")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "403", description = "Not the owner of this ticket")
    @ApiResponse(responseCode = "404", description = "Ticket not found")
    @ApiResponse(responseCode = "409", description = "Booking is not modifiable")
    @DeleteMapping("/{ticketId}/seat")
    ResponseEntity<TicketResponse> deselectSeat(@PathVariable UUID ticketId);
}
