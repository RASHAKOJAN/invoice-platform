package com.invoiceplatform.invoice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.invoice-created}")
    private String invoiceCreatedTopic;

    @Value("${app.kafka.topics.invoice-status-changed}")
    private String invoiceStatusChangedTopic;

    @Bean
    public NewTopic invoiceCreatedTopic() {
        return TopicBuilder.name(invoiceCreatedTopic).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic invoiceStatusChangedTopic() {
        return TopicBuilder.name(invoiceStatusChangedTopic).partitions(3).replicas(1).build();
    }
}
