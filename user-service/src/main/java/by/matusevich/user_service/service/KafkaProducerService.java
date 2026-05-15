package by.matusevich.user_service.service;

import by.matusevich.user_service.dto.UserEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topic.user-events}")
    private String userEventsTopic;

    public void sendUserEvent(UserEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(userEventsTopic, event.getEmail(), message);
            log.info("User event sent to Kafka: {}", event);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user event: {}", event, e);
            throw new RuntimeException("Failed to serialize user event", e);
        }
    }
}