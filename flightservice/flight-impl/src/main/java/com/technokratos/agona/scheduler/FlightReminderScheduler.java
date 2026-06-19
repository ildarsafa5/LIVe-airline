package com.technokratos.agona.scheduler;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.FlightInfo;
import com.technokratos.agona.dtos.events.FlightReminderEvent;
import com.technokratos.agona.dtos.events.PassengerSeat;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Booking;
import com.technokratos.agona.model.Flight;
import com.technokratos.agona.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightReminderScheduler {

    private final BookingRepository bookingRepository;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;

    @Scheduled(cron = "${booking.reminder-cron}")
    @Transactional
    public void sendReminders() {
        Instant now = Instant.now();
        Instant tomorrowStart = now.truncatedTo(ChronoUnit.DAYS).plus(1, ChronoUnit.DAYS);
        Instant tomorrowEnd = tomorrowStart.plus(1, ChronoUnit.DAYS);

        List<Booking> bookings = bookingRepository.findConfirmedForDepartureBetween(tomorrowStart, tomorrowEnd);

        if (bookings.isEmpty()) {
            return;
        }

        log.info("Sending {} flight reminders", bookings.size());

        for (Booking booking : bookings) {
            publishReminder(booking, now);
        }
    }

    private void publishReminder(Booking booking, Instant now) {
        Flight flight = booking.getTickets().get(0).getFlight();

        FlightInfo flightInfo = FlightInfo.builder()
                .flightNumber(flight.getFlightNumber())
                .departureCity(flight.getDepartureAirport().getCity())
                .arrivalCity(flight.getArrivalAirport().getCity())
                .departureTime(toOffsetDateTime(flight.getDepartureTime(), flight.getDepartureAirport().getTimezone()))
                .arrivalTime(toOffsetDateTime(flight.getArrivalTime(), flight.getArrivalAirport().getTimezone()))
                .build();

        List<PassengerSeat> passengers = booking.getTickets().stream()
                .map(t -> PassengerSeat.builder()
                        .firstName(t.getFirstName())
                        .lastName(t.getLastName())
                        .middleName(t.getMiddleName())
                        .seatNumber(t.getFlightSeat() != null
                                ? t.getFlightSeat().getAircraftSeat().getSeatNumber()
                                : null)
                        .build())
                .toList();

        FlightReminderEvent event = FlightReminderEvent.builder()
                .messageId(UUID.randomUUID())
                .email(booking.getUserEmail())
                .bookingId(booking.getId())
                .flight(flightInfo)
                .passengers(passengers)
                .reminderSentAt(now)
                .build();

        outboxWriter.write(
                topics.getFlightReminder(),
                "booking",
                booking.getId().toString(),
                booking.getUserEmail(),
                event
        );
    }

    private OffsetDateTime toOffsetDateTime(Instant instant, String timezone) {
        return instant.atZone(ZoneId.of(timezone)).toOffsetDateTime();
    }
}