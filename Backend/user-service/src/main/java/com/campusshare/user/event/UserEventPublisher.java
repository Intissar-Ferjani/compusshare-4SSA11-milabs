package com.campusshare.user.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    private static final String EXCHANGE = "campusshare.user.exchange";
    private static final String ROUTING_KEY = "user.registered";

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRegistered(UserRegisteredEvent event) {
        try {
            log.info("\n============================================================");
            log.info("       CAMPUSSHARE - RABBITMQ PRODUCER");
            log.info("============================================================");
            log.info("[PRODUCER] SERVICE       : USER-SERVICE");
            log.info("[PRODUCER] EVENT         : user.registered");
            log.info("[PRODUCER] STATUS        : PREPARING MESSAGE");
            log.info("[PRODUCER] USER ID       : {}", event.getUserId());
            log.info("[PRODUCER] EMAIL         : {}", event.getEmail());
            log.info("[PRODUCER] EXCHANGE      : {}", EXCHANGE);
            log.info("[PRODUCER] ROUTING KEY   : {}", ROUTING_KEY);
            log.info("------------------------------------------------------------");

            Map<String, Object> message = new HashMap<>();
            message.put("eventType", "USER_REGISTERED");
            message.put("userId", event.getUserId());
            message.put("email", event.getEmail());
            message.put("occurredAt", event.getOccurredAt().toString());

            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, message);

            log.info("[PRODUCER] STATUS        : MESSAGE ENVOYÉ À RABBITMQ");
            log.info("============================================================\n");

        } catch (Exception e) {
            log.error("\n============================================================");
            log.error("       CAMPUSSHARE - RABBITMQ PRODUCER ERROR");
            log.error("============================================================");
            log.error("[PRODUCER] SERVICE       : USER-SERVICE");
            log.error("[PRODUCER] EVENT         : user.registered");
            log.error("[PRODUCER] STATUS        : ÉCHEC D'ENVOI");
            log.error("[PRODUCER] ERROR         : {}", e.getMessage());
            log.error("============================================================\n");
        }
    }
}
