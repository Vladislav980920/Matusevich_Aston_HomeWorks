package by.matusevich.user_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User Service API")
                        .description("REST API для управления пользователями с поддержкой HATEOAS\n\n" +
                                "## Возможности API:\n" +
                                "- CRUD операции с пользователями\n" +
                                "- Поиск по имени и возрасту\n" +
                                "- Статистика (количество пользователей, средний возраст)\n" +
                                "- HATEOAS ссылки для навигации\n" +
                                "- Интеграция с Kafka для отправки уведомлений")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("User Service Team")
                                .email("support@example.com")
                                .url("https://example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort).description("Local Development Server"),
                        new Server().url("http://localhost:8080").description("Default Server")
                ));
    }
}