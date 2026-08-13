package com.invoiceplatform.payment.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.payment-received}")
    private String paymentReceivedTopic;

    @Bean
    public NewTopic paymentReceivedTopic() {
        return TopicBuilder.name(paymentReceivedTopic).partitions(3).replicas(1).build();
    }
}
