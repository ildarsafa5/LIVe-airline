package com.technokratos.agona.service;

import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.AirportCreatedEvent;
import com.technokratos.agona.dtos.request.AirportRequest;
import com.technokratos.agona.exception.AirportAlreadyExistsException;
import com.technokratos.agona.exception.AirportNotFoundException;
import com.technokratos.agona.exceptions.ValidationException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Airport;
import com.technokratos.agona.repository.AirportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AirportServiceTest {

    @Mock private AirportRepository airportRepository;
    @Mock private OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics = new KafkaTopicsProperties();

    private AirportService service;

    @BeforeEach
    void setUp() {
        topics.setAirportCreated("airport-created");
        service = new AirportService(airportRepository, topics, outboxWriter);
    }

    @Test
    void getAllReturnsRepoList() {
        Airport a = Airport.builder().code("SVO").city("Москва").build();
        when(airportRepository.findAll()).thenReturn(List.of(a));

        assertThat(service.getAll()).containsExactly(a);
    }

    @Test
    void getByIdReturnsAirport() {
        UUID id = UUID.randomUUID();
        Airport a = Airport.builder().id(id).code("SVO").build();
        when(airportRepository.findById(id)).thenReturn(Optional.of(a));

        assertThat(service.getById(id)).isSameAs(a);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(airportRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(AirportNotFoundException.class);
    }

    @Test
    void getByCodeReturnsAirport() {
        Airport a = Airport.builder().code("SVO").build();
        when(airportRepository.findByCode("SVO")).thenReturn(Optional.of(a));

        assertThat(service.getByCode("SVO")).isSameAs(a);
    }

    @Test
    void getByCodeThrowsWhenMissing() {
        when(airportRepository.findByCode("XXX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByCode("XXX"))
                .isInstanceOf(AirportNotFoundException.class);
    }

    @Test
    void createUppercasesCodeAndPublishesEvent() {
        AirportRequest req = new AirportRequest();
        req.setCode("svo");
        req.setCity("Москва");
        req.setCityEn("Moscow");
        req.setTimezone("Europe/Moscow");
        when(airportRepository.existsByCode("svo")).thenReturn(false);
        when(airportRepository.save(any(Airport.class))).thenAnswer(inv -> {
            Airport a = inv.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        Airport created = service.create(req);

        assertThat(created.getCode()).isEqualTo("SVO");
        assertThat(created.getCityEn()).isEqualTo("Moscow");

        ArgumentCaptor<AirportCreatedEvent> eventCaptor = ArgumentCaptor.forClass(AirportCreatedEvent.class);
        verify(outboxWriter).write(eq("airport-created"), eq("airport"), any(String.class), eq("SVO"), eventCaptor.capture());
        assertThat(eventCaptor.getValue().getCity()).isEqualTo("Moscow");
    }

    @Test
    void createRejectsDuplicateCode() {
        AirportRequest req = new AirportRequest();
        req.setCode("svo");
        req.setTimezone("Europe/Moscow");
        when(airportRepository.existsByCode("svo")).thenReturn(true);

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(AirportAlreadyExistsException.class);
        verify(outboxWriter, never()).write(any(), any(), any(), any(), any());
    }

    @Test
    void createRejectsInvalidTimezone() {
        AirportRequest req = new AirportRequest();
        req.setCode("svo");
        req.setTimezone("Not/Real");

        assertThatThrownBy(() -> service.create(req))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Not/Real");
    }

    @Test
    void updateChangesFields() {
        UUID id = UUID.randomUUID();
        Airport existing = Airport.builder()
                .id(id).code("SVO").city("Москва").cityEn("Moscow").timezone("Europe/Moscow").build();
        when(airportRepository.findById(id)).thenReturn(Optional.of(existing));

        AirportRequest req = new AirportRequest();
        req.setCity("МосКва-2");
        req.setCityEn("Moscow-2");
        req.setTimezone("Europe/London");

        Airport result = service.update(id, req);

        assertThat(result.getCity()).isEqualTo("МосКва-2");
        assertThat(result.getCityEn()).isEqualTo("Moscow-2");
        assertThat(result.getTimezone()).isEqualTo("Europe/London");
    }

    @Test
    void updateValidatesTimezone() {
        UUID id = UUID.randomUUID();
        when(airportRepository.findById(id)).thenReturn(Optional.of(Airport.builder().id(id).build()));
        AirportRequest req = new AirportRequest();
        req.setTimezone("garbage/garbage");

        assertThatThrownBy(() -> service.update(id, req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void deleteCallsRepoWhenExists() {
        UUID id = UUID.randomUUID();
        when(airportRepository.existsById(id)).thenReturn(true);

        service.delete(id);

        verify(airportRepository).deleteById(id);
    }

    @Test
    void deleteThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(airportRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(AirportNotFoundException.class);
    }
}
