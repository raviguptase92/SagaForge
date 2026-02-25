package io.sagaforge.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI sagaForgeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SagaForge Demo API")
                        .description("Order Processing System API for the SagaForge orchestration demo. " +
                                "Start an order saga (Order Created → Payment Reserved → Inventory Reserved → " +
                                "Shipment Scheduled → Confirmation Sent) and query saga status.")
                        .version("0.1.0")
                        .contact(new Contact()
                                .name("SagaForge")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local server")));
    }
}
