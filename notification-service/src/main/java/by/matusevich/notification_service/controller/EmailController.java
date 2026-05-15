package by.matusevich.notification_service.controller;

import by.matusevich.notification_service.dto.EmailRequest;
import by.matusevich.notification_service.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<Void> sendEmail(@Valid @RequestBody EmailRequest request) {
        log.info("Received API request to send email to: {}", request.getTo());
        emailService.sendCustomEmail(request.getTo(), request.getSubject(), request.getText());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send-created")
    public ResponseEntity<Void> sendCreatedEmail(@RequestParam String email) {
        log.info("Received API request to send created email to: {}", email);
        emailService.sendAccountCreatedEmail(email, null);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send-deleted")
    public ResponseEntity<Void> sendDeletedEmail(@RequestParam String email) {
        log.info("Received API request to send deleted email to: {}", email);
        emailService.sendAccountDeletedEmail(email);
        return ResponseEntity.ok().build();
    }
}
