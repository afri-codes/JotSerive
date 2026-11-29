package tz.com.jotStakeholder.jotStakeHolderService.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.*;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
@RequiredArgsConstructor
@Slf4j
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String kafkaBootstrapServers;

    /** Producer Factory */
    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        JsonSerializer<Object> serializer = new JsonSerializer<>(objectMapper);
        serializer.setAddTypeInfo(false); // ensures type info for deserialization

        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, serializer);

        return new DefaultKafkaProducerFactory<>(config, new StringSerializer(), serializer);
    }

    /** Kafka Template */
    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }

    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AdmissionStatusCallbackDto> consumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);

        JsonDeserializer<AdmissionStatusCallbackDto> jsonDeserializer =
                new JsonDeserializer<>(AdmissionStatusCallbackDto.class, objectMapper);
        jsonDeserializer.addTrustedPackages("*");
        jsonDeserializer.setUseTypeMapperForKey(false);
        // ECMS may send a __TypeId__ header naming its own class; ignore it and always use the DTO
        jsonDeserializer.setUseTypeHeaders(false);

        // Log and skip records that cannot be deserialized instead of blocking the partition
        ErrorHandlingDeserializer<AdmissionStatusCallbackDto> deserializer =
                new ErrorHandlingDeserializer<>(jsonDeserializer);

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


    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AssignmentCallbackDto> assignmentConsumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        log.info("Setting up Assignment Consumer Factory with Kafka Bootstrap Servers: {}", kafkaBootstrapServers);

        JsonDeserializer<AssignmentCallbackDto> deserializer =
                new JsonDeserializer<>(AssignmentCallbackDto.class, objectMapper);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeMapperForKey(false);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AssignmentCallbackDto> kafkaAssignmentListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AssignmentCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(assignmentConsumerFactory());
        return factory;
    }



    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AdjournmentCallbackDto> adjournmentConsumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JsonDeserializer<AdjournmentCallbackDto> deserializer =
                new JsonDeserializer<>(AdjournmentCallbackDto.class, objectMapper);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeMapperForKey(false);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AdjournmentCallbackDto> kafkaAdjournmentListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AdjournmentCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(adjournmentConsumerFactory());
        return factory;
    }


    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, SubsequentStatusCallbackDto> subsequentStatusconsumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JsonDeserializer<SubsequentStatusCallbackDto> deserializer =
                new JsonDeserializer<>(SubsequentStatusCallbackDto.class, objectMapper);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeMapperForKey(false);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, SubsequentStatusCallbackDto> kafkaSubsequentListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, SubsequentStatusCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(subsequentStatusconsumerFactory());
        return factory;
    }





    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AppealNoticeCallbackDto> appealNoticeconsumerFactory() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JsonDeserializer<AppealNoticeCallbackDto> deserializer =
                new JsonDeserializer<>(AppealNoticeCallbackDto.class, objectMapper);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeMapperForKey(false);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AppealNoticeCallbackDto> kafkaAppealNoticeListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AppealNoticeCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(appealNoticeconsumerFactory());
        return factory;
    }




}
