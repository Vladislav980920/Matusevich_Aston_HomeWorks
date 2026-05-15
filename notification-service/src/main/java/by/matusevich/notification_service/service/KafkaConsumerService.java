package by.matusevich.notification_service.service;

import by.matusevich.notification_service.dto.UserEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${kafka.topic.user-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserEvent(String message) {
        log.info("Received user event: {}", message);

        try {
            UserEvent event = objectMapper.readValue(message, UserEvent.class);

            if ("CREATED".equals(event.getOperation())) {
                emailService.sendAccountCreatedEmail(event.getEmail(), null);
            } else if ("DELETED".equals(event.getOperation())) {
                emailService.sendAccountDeletedEmail(event.getEmail());
            } else {
                log.warn("Unknown operation: {}", event.getOperation());
            }
        } catch (IOException e) {
            log.error("Failed to parse user event: {}", message, e);
        }
    }
}
