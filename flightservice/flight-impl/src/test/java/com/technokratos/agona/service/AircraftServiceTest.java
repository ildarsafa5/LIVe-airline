package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.AircraftRequest;
import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.exception.AircraftNotFoundException;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.model.Aircraft;
import com.technokratos.agona.model.AircraftSeat;
import com.technokratos.agona.repository.AircraftRepository;
import com.technokratos.agona.repository.AircraftSeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AircraftServiceTest {

    @Mock private AircraftRepository aircraftRepository;
    @Mock private AircraftSeatRepository aircraftSeatRepository;

    private AircraftService service;

    @BeforeEach
    void setUp() {
        service = new AircraftService(aircraftRepository, aircraftSeatRepository);
    }

    @Test
    void getByIdReturnsAircraft() {
        UUID id = UUID.randomUUID();
        Aircraft a = Aircraft.builder().id(id).model("B737").build();
        when(aircraftRepository.findById(id)).thenReturn(Optional.of(a));

        assertThat(service.getById(id)).isSameAs(a);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(aircraftRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(AircraftNotFoundException.class);
    }

    @Test
    void getAllReturnsList() {
        Aircraft a1 = Aircraft.builder().model("B737").build();
        Aircraft a2 = Aircraft.builder().model("A320").build();
        when(aircraftRepository.findAll()).thenReturn(List.of(a1, a2));

        assertThat(service.getAll()).containsExactly(a1, a2);
    }

    @Test
    void createBuildsSeatsForBusinessAndEconomyRows() {
        AircraftRequest req = new AircraftRequest();
        req.setModel("Custom-100");
        req.setBusinessRows(2);
        req.setEconomyRows(3);
        req.setSeatsLettersRow("ABCD");
        req.setBusinessExtraPrice(new BigDecimal("500"));
        req.setEconomyExtraPrice(new BigDecimal("100"));

        when(aircraftRepository.save(any(Aircraft.class))).thenAnswer(inv -> inv.getArgument(0));

        Aircraft result = service.create(req);

        assertThat(result.getModel()).isEqualTo("Custom-100");
        assertThat(result.getEconomySeats()).isEqualTo(3 * 4);   // 12
        assertThat(result.getBusinessSeats()).isEqualTo(2 * 4);  // 8

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<AircraftSeat>> captor = ArgumentCaptor.forClass(List.class);
        verify(aircraftSeatRepository).saveAll(captor.capture());

        List<AircraftSeat> seats = captor.getValue();
        assertThat(seats).hasSize(20);
        // строка 1, бизнес
        assertThat(seats.get(0).getSeatNumber()).isEqualTo("1A");
        assertThat(seats.get(0).getSeatClass()).isEqualTo(SeatClass.BUSINESS);
        assertThat(seats.get(0).getExtraPrice()).isEqualByComparingTo("500");
        // последний бизнес — 2D
        assertThat(seats.get(7).getSeatNumber()).isEqualTo("2D");
        assertThat(seats.get(7).getSeatClass()).isEqualTo(SeatClass.BUSINESS);
        // первый эконом — 3A
        assertThat(seats.get(8).getSeatNumber()).isEqualTo("3A");
        assertThat(seats.get(8).getSeatClass()).isEqualTo(SeatClass.ECONOMY);
        assertThat(seats.get(8).getExtraPrice()).isEqualByComparingTo("100");
        // последний эконом — 5D
        assertThat(seats.get(19).getSeatNumber()).isEqualTo("5D");
    }

    @Test
    void createRejectsZeroTotalRows() {
        AircraftRequest req = new AircraftRequest();
        req.setBusinessRows(0);
        req.setEconomyRows(0);
        req.setSeatsLettersRow("AB");

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("one row");
    }

    @Test
    void deleteCallsRepoWhenExists() {
        UUID id = UUID.randomUUID();
        when(aircraftRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(aircraftRepository).deleteById(id);
    }

    @Test
    void deleteThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(aircraftRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(AircraftNotFoundException.class);
    }
}
