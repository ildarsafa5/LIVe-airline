package com.technokratos.agona.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.enums.EventType;
import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.repository.OutboxEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutboxEventServiceTest {

    @Mock
    private OutboxEventRepository repository;

    private OutboxEventService service;

    @BeforeEach
    void setUp() {
        service = new OutboxEventService(repository, new ObjectMapper().findAndRegisterModules());
        when(repository.save(any(OutboxEvent.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void saveClientRequest_producesClientRegisteredPayload() {
        ClientRequest req = new ClientRequest();
        req.setFirstName("Иван");
        req.setLastName("Иванов");
        req.setDateOfBirth(LocalDate.of(1990, 1, 1));

        OutboxEvent event = service.saveClientRequest(req);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(repository).save(captor.capture());
        OutboxEvent saved = captor.getValue();
        assertThat(saved.getEventType()).isEqualTo(EventType.CLIENT_REGISTERED);
        assertThat(saved.isSent()).isFalse();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getPayload()).contains("Иван").contains("Иванов");
        assertThat(saved.getTopic()).isEqualTo("client-registered");
        assertThat(event).isSameAs(saved);
    }

    @Test
    void saveCabbieRequest_producesCabbieRegisteredPayload() {
        CabbieRequest req = new CabbieRequest();
        req.setFirstName("Пётр");
        req.setLastName("Петров");
        req.setPhone("+79991112233");
        req.setCity("Казань");
        req.setPrice(new BigDecimal("500.00"));

        service.saveCabbieRequest(req);

        ArgumentCaptor<OutboxEvent> captor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(repository).save(captor.capture());
        OutboxEvent saved = captor.getValue();
        assertThat(saved.getEventType()).isEqualTo(EventType.CABBIE_REGISTERED);
        assertThat(saved.getPayload()).contains("Пётр").contains("+79991112233");
        assertThat(saved.getTopic()).isEqualTo("cabbie-registered");
    }
}
