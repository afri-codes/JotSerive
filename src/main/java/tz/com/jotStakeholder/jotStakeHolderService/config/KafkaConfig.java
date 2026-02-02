package tz.com.jotStakeholder.jotStakeHolderService.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AdmissionStatusCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@RequiredArgsConstructor
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String kafkaBootstrapServers;

    /** Producer Factory */
    @Bean
    public ProducerFactory<String, ApplicationDto> producerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<ApplicationDto> serializer = new JsonSerializer<>(objectMapper);
        serializer.setAddTypeInfo(true); // ensures type info for deserialization

        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, serializer);

        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
    }

    /** Kafka Template */
    @Bean
    public KafkaTemplate<String, ApplicationDto> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AdmissionStatusCallbackDto> consumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JsonDeserializer<AdmissionStatusCallbackDto> deserializer =
                new JsonDeserializer<>(AdmissionStatusCallbackDto.class, objectMapper);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeMapperForKey(true);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AdmissionStatusCallbackDto> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AdmissionStatusCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

}
