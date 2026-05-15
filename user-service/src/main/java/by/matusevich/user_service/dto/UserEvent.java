package by.matusevich.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private String email;
    private String operation; // "CREATED" or "DELETED"
    private LocalDateTime timestamp;
    private Long userId;
}