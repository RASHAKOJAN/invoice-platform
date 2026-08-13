package com.invoiceplatform.notification.config;

import com.invoiceplatform.notification.events.dto.InvoiceCreatedEvent;
import com.invoiceplatform.notification.events.dto.InvoiceStatusChangedEvent;
import com.invoiceplatform.notification.events.dto.PaymentReceivedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * notification-service fans in three topics, each carrying a different event
 * type produced by a different service. Spring Kafka's default JsonDeserializer
 * trusts the producer's "__TypeId__" header, but that header names the
 * PRODUCER's class (e.g. com.invoiceplatform.invoice.events.dto.InvoiceCreatedEvent),
 * which doesn't exist on this service's classpath. Each factory below disables
 * type headers and hard-codes the local, consumer-owned DTO to deserialize into.
 */
@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    private <T> ConsumerFactory<String, T> consumerFactory(String groupId, Class<T> targetType) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        JsonDeserializer<T> jsonDeserializer = new JsonDeserializer<>(targetType, false);
        jsonDeserializer.addTrustedPackages("com.invoiceplatform.notification.events.dto");
        ErrorHandlingDeserializer<T> errorHandlingDeserializer = new ErrorHandlingDeserializer<>(jsonDeserializer);

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), errorHandlingDeserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, InvoiceCreatedEvent> invoiceCreatedListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, InvoiceCreatedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory("notification-service-invoice-created", InvoiceCreatedEvent.class));
        return factory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, InvoiceStatusChangedEvent> invoiceStatusChangedListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, InvoiceStatusChangedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory("notification-service-invoice-status-changed", InvoiceStatusChangedEvent.class));
        return factory;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentReceivedEvent> paymentReceivedListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, PaymentReceivedEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory("notification-service-payment-received", PaymentReceivedEvent.class));
        return factory;
    }
}
