
import by.matusevich.notification_service.dto.EmailRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmailIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JavaMailSender mailSender;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void sendEmail_ShouldReturnOk() throws Exception {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        EmailRequest request = new EmailRequest(
                "test@example.com",
                "Test Subject",
                "Test content"
        );

        mockMvc.perform(post("/api/email/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendCreatedEmail_ShouldReturnOk() throws Exception {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/email/send-created")
                        .param("email", "user@example.com"))
                .andExpect(status().isOk());

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendDeletedEmail_ShouldReturnOk() throws Exception {
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/email/send-deleted")
                        .param("email", "user@example.com"))
                .andExpect(status().isOk());

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendEmail_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        EmailRequest request = new EmailRequest(
                "invalid-email",
                "Subject",
                "Content"
        );

        mockMvc.perform(post("/api/email/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendEmail_WithEmptySubject_ShouldReturnBadRequest() throws Exception {
        EmailRequest request = new EmailRequest(
                "test@example.com",
                "",
                "Content"
        );

        mockMvc.perform(post("/api/email/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void sendEmail_WithEmptyText_ShouldReturnBadRequest() throws Exception {
        EmailRequest request = new EmailRequest(
                "test@example.com",
                "Subject",
                ""
        );

        mockMvc.perform(post("/api/email/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}