package com.technokratos.agona.security.config.evaluator;

import com.technokratos.agona.dtos.response.AccountResponse;
import com.technokratos.agona.repository.BookingRepository;
import com.technokratos.agona.repository.TicketRepository;
import com.technokratos.agona.security.userdetails.AccountUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FlightPermissionEvaluator implements PermissionEvaluator {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        return false;
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        String currentEmail = ((AccountUserDetails) authentication.getPrincipal()).getEmail();
        return switch (targetType) {
            case "Booking" -> bookingRepository.existsByIdAndUserEmail((UUID) targetId, currentEmail);
            case "Ticket" -> ticketRepository.findBookingIdByTicketId((UUID) targetId)
                    .map(booking -> bookingRepository.existsByIdAndUserEmail(booking, currentEmail))
                    .orElse(false);
            default -> false;
        };
    }
}
