package com.technokratos.agona.job;

import com.technokratos.agona.producer.AuthProducer;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SendEventsJob {

    private final AuthProducer authProducer;

    public SendEventsJob(AuthProducer authProducer) {
        this.authProducer = authProducer;
    }

    @Scheduled(fixedDelayString = "${outbox-event.fixed-delay}")
    public void sendMessage() {
        authProducer.sendMessage();
    }
}
