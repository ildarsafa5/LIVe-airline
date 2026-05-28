package com.technokratos.agona.service;

import com.technokratos.agona.model.InboxEvent;
import com.technokratos.agona.repository.InboxEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InboxEventServiceTest {

    @Mock
    private InboxEventRepository repository;

    private InboxEventService service;

    @BeforeEach
    void setUp() {
        service = new InboxEventService(repository);
    }

    @Test
    void findByMessageId_returnsEntityWhenPresent() {
        UUID msgId = UUID.randomUUID();
        InboxEvent ie = new InboxEvent();
        ie.setMessageId(msgId);
        when(repository.findByMessageId(msgId)).thenReturn(Optional.of(ie));

        assertThat(service.findByMessageId(msgId)).isSameAs(ie);
    }

    @Test
    void findByMessageId_returnsNullWhenAbsent() {
        UUID msgId = UUID.randomUUID();
        when(repository.findByMessageId(msgId)).thenReturn(Optional.empty());

        assertThat(service.findByMessageId(msgId)).isNull();
    }

    @Test
    void save_setsMessageIdAndCreatedAt() {
        UUID msgId = UUID.randomUUID();
        when(repository.save(any(InboxEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        service.save(msgId);

        ArgumentCaptor<InboxEvent> captor = ArgumentCaptor.forClass(InboxEvent.class);
        verify(repository).save(captor.capture());
        InboxEvent saved = captor.getValue();
        assertThat(saved.getMessageId()).isEqualTo(msgId);
        assertThat(saved.getCreatedAt()).isNotNull();
    }
}
