package com.technokratos.agona.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.service.ClientService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;


@Component
public class UserConsumer {

    private final ObjectMapper objectMapper;
    private final ClientService clientService;

    public UserConsumer(ObjectMapper objectMapper, ClientService clientService) {
        this.objectMapper = objectMapper;
        this.clientService = clientService;
    }

    @KafkaListener(topics = "client-registered",groupId = "user-service-group")
    public void consume(String message, Acknowledgment ack) throws JsonProcessingException {
        ClientRequest clientRequest = objectMapper.readValue(message, ClientRequest.class);
        clientService.save(clientRequest);
        ack.acknowledge();
    }
}
