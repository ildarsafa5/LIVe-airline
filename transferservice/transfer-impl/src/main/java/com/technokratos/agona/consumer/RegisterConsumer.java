package com.technokratos.agona.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.service.CabbieService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;


@Component
public class RegisterConsumer {

    private final ObjectMapper objectMapper;
    private final CabbieService cabbieService;

    public RegisterConsumer(ObjectMapper objectMapper, CabbieService cabbieService) {
        this.objectMapper = objectMapper;
        this.cabbieService = cabbieService;
    }

    @KafkaListener(topics = "cabbie-registered")
    public void consume(String message, Acknowledgment ack) throws JsonProcessingException {
        CabbieRequest cabbieRequest = objectMapper.readValue(message, CabbieRequest.class);
        cabbieService.save(cabbieRequest);
        ack.acknowledge();
    }
}
