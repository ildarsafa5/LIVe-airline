package com.technokratos.agona.client;

import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.exceptions.NotFoundException;
import com.technokratos.agona.exceptions.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FlightClient {

    private final RestTemplate restTemplate;

    @Value("${flight-service.url}")
    private String flightServiceUrl;

    public BookingResponse getBookingById(UUID bookingId) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<BookingResponse> response = restTemplate.exchange(
                    "%s/api/bookings/%s".formatted(flightServiceUrl, bookingId),
                    HttpMethod.GET,
                    entity,
                    BookingResponse.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Booking %s not found".formatted(bookingId));
        } catch (Exception e) {
            throw new ServiceException("Flight service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FlightResponse getFlightById(UUID flightId) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<FlightResponse> response = restTemplate.exchange(
                    "%s/api/flights/%s".formatted(flightServiceUrl, flightId),
                    HttpMethod.GET,
                    entity,
                    FlightResponse.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Flight %s not found".formatted(flightId));
        } catch (Exception e) {
            throw new ServiceException("Flight service unavailable", HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

}
