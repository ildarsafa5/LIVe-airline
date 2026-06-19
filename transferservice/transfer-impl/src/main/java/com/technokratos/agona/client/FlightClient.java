package com.technokratos.agona.client;

import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.exceptions.NotFoundException;
import com.technokratos.agona.exceptions.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightClient {

    private final RestTemplate restTemplate;

    @Value("${flight-service.url}")
    private String flightServiceUrl;

    public BookingResponse getBookingById(UUID bookingId) {
        String url = "%s/api/bookings/%s".formatted(flightServiceUrl, bookingId);
        try {
            return restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, BookingResponse.class).getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Booking %s not found".formatted(bookingId));
        } catch (Exception e) {
            log.error("Failed to fetch booking {} from flight-service ({}): {}", bookingId, url, e.toString(), e);
            throw new ServiceException("Flight service unavailable: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    public FlightResponse getFlightById(UUID flightId) {
        String url = "%s/api/flights/%s".formatted(flightServiceUrl, flightId);
        try {
            return restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, FlightResponse.class).getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Flight %s not found".formatted(flightId));
        } catch (Exception e) {
            log.error("Failed to fetch flight {} from flight-service ({}): {}", flightId, url, e.toString(), e);
            throw new ServiceException("Flight service unavailable: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

}
