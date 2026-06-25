package com.wellcalm.mail.config;

import com.wellcalm.common.event.*;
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

@EnableKafka
@Configuration
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    private Map<String, Object> baseConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "mail-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class.getName());
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        config.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        return config;
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> factory(
            ConsumerFactory<String, T> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, T> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }

    // ---- UserRegisteredEvent ----
    @Bean
    public ConsumerFactory<String, UserRegisteredEvent> userRegisteredConsumerFactory() {
        Map<String, Object> config = baseConfig();
        return new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JsonDeserializer<>(UserRegisteredEvent.class)));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserRegisteredEvent> userRegisteredKafkaListenerContainerFactory() {
        return factory(userRegisteredConsumerFactory());
    }

    // ---- AppointmentCreatedEvent ----
    @Bean
    public ConsumerFactory<String, AppointmentCreatedEvent> appointmentCreatedConsumerFactory() {
        Map<String, Object> config = baseConfig();
        return new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JsonDeserializer<>(AppointmentCreatedEvent.class)));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AppointmentCreatedEvent> appointmentCreatedKafkaListenerContainerFactory() {
        return factory(appointmentCreatedConsumerFactory());
    }

    // ---- ExpertApplicationEvent ----
    @Bean
    public ConsumerFactory<String, ExpertApplicationEvent> expertApplicationConsumerFactory() {
        Map<String, Object> config = baseConfig();
        return new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JsonDeserializer<>(ExpertApplicationEvent.class)));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ExpertApplicationEvent> expertApplicationKafkaListenerContainerFactory() {
        return factory(expertApplicationConsumerFactory());
    }

    // ---- ExpertApprovedEvent ----
    @Bean
    public ConsumerFactory<String, ExpertApprovedEvent> expertApprovedConsumerFactory() {
        Map<String, Object> config = baseConfig();
        return new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JsonDeserializer<>(ExpertApprovedEvent.class)));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ExpertApprovedEvent> expertApprovedKafkaListenerContainerFactory() {
        return factory(expertApprovedConsumerFactory());
    }

    // ---- AppointmentApprovalEvent ----
    @Bean
    public ConsumerFactory<String, AppointmentApprovalEvent> appointmentApprovalConsumerFactory() {
        Map<String, Object> config = baseConfig();
        return new DefaultKafkaConsumerFactory<>(config,
                new StringDeserializer(),
                new ErrorHandlingDeserializer<>(new JsonDeserializer<>(AppointmentApprovalEvent.class)));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AppointmentApprovalEvent> appointmentApprovalKafkaListenerContainerFactory() {
        return factory(appointmentApprovalConsumerFactory());
    }
}
