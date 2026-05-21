package by.matusevich.notification_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@yoursite.com}")
    private String fromAddress;

    @Value("${app.site.url:yoursite.com}")
    private String siteUrl;

    public void sendAccountCreatedEmail(String toEmail, String userName) {
        String subject = "Ваш аккаунт успешно создан";
        String text = String.format(
                "Здравствуйте, %s!\n\n" +
                        "Ваш аккаунт на сайте %s был успешно создан.\n\n" +
                        "С уважением,\nКоманда %s",
                userName != null ? userName : toEmail,
                siteUrl,
                siteUrl
        );

        sendEmail(toEmail, subject, text);
        log.info("Account created email sent to: {}", toEmail);
    }

    public void sendAccountDeletedEmail(String toEmail) {
        String subject = "Ваш аккаунт был удалён";
        String text = String.format(
                "Здравствуйте!\n\n" +
                        "Ваш аккаунт на сайте %s был удалён.\n\n" +
                        "Если вы не запрашивали удаление, пожалуйста, свяжитесь с поддержкой.\n\n" +
                        "С уважением,\nКоманда %s",
                siteUrl,
                siteUrl
        );

        sendEmail(toEmail, subject, text);
        log.info("Account deleted email sent to: {}", toEmail);
    }

    public void sendCustomEmail(String toEmail, String subject, String text) {
        sendEmail(toEmail, subject, text);
        log.info("Custom email sent to: {}", toEmail);
    }

    private void sendEmail(String toEmail, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}