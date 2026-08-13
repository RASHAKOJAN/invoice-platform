package com.invoiceplatform.invoice;

import com.invoiceplatform.invoice.web.dto.CreateInvoiceRequest;
import com.invoiceplatform.invoice.web.dto.InvoiceLineItemRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Spins up a real Postgres (Testcontainers) and an embedded Kafka broker so
 * the full create-invoice -> publish-event path is exercised, not mocked.
 */
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = {"invoice.created.v1", "invoice.status-changed.v1", "payment.received.v1"})
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        // The ${spring.embedded.kafka.brokers} placeholder is only resolved when
        // supplied this way (a @SpringBootTest/@TestPropertySource property) —
        // NOT via @DynamicPropertySource, which registers its return value
        // verbatim without placeholder resolution.
        properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}"
)
class InvoiceApiIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("invoices_db")
            .withUsername("invoices_user")
            .withPassword("invoices_pass");

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Test
    void createInvoice_persistsAndReturnsCreated() {
        CreateInvoiceRequest request = new CreateInvoiceRequest(
                "Acme Corp", "billing@acme.test", "usd", LocalDate.now().plusDays(14),
                List.of(new InvoiceLineItemRequest("Consulting hours", new BigDecimal("10"), new BigDecimal("150.00")))
        );

        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/invoices", request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("Acme Corp").contains("SENT");
    }
}
