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
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;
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

    // These consumer factories are built by hand, so Spring Boot's spring.kafka.consumer.* settings
    // do not reach them unless passed in explicitly. Without this, Kafka's default "latest" applies.
    @Value("${spring.kafka.consumer.auto-offset-reset:earliest}")
    private String autoOffsetReset;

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
        return ecmsConsumerFactory(AdmissionStatusCallbackDto.class);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AdmissionStatusCallbackDto> kafkaListenerContainerFactory() {
        log.info("Nimefika hapa mbona");
        ConcurrentKafkaListenerContainerFactory<String, AdmissionStatusCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }


    /** Consumer Factory */
    @Bean
    public ConsumerFactory<String, AssignmentCallbackDto> assignmentConsumerFactory() {
        return ecmsConsumerFactory(AssignmentCallbackDto.class);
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
        return ecmsConsumerFactory(AdjournmentCallbackDto.class);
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
        return ecmsConsumerFactory(SubsequentStatusCallbackDto.class);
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
        return ecmsConsumerFactory(AppealNoticeCallbackDto.class);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AppealNoticeCallbackDto> kafkaAppealNoticeListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, AppealNoticeCallbackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(appealNoticeconsumerFactory());
        return factory;
    }

    /** Consumer Factory for Adjournment pushed to GovESB (govesb-push-update-topic, govesb-coa-push-update-details-topic) */
    @Bean
    public ConsumerFactory<String, Adjournment> govesbAdjournmentConsumerFactory() {
        return ecmsConsumerFactory(Adjournment.class);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Adjournment> kafkaGovesbAdjournmentListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Adjournment> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(govesbAdjournmentConsumerFactory());
        return factory;
    }

    /** Consumer Factory for decisions from ECMS (case-proceeding-decision-topic, coa-case-decision-topic) */
    @Bean
    public ConsumerFactory<String, CivilDecisionAndProceedingCallBackDto> decisionConsumerFactory() {
        return ecmsConsumerFactory(CivilDecisionAndProceedingCallBackDto.class);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, CivilDecisionAndProceedingCallBackDto> kafkaDecisionListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, CivilDecisionAndProceedingCallBackDto> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(decisionConsumerFactory());
        return factory;
    }

    /** Consumer Factory for Decision pushed to GovESB (govesb-push-decision-proceeding-topic, govesb-coa-push-decision-details-topic) */
    @Bean
    public ConsumerFactory<String, Decision> govesbDecisionConsumerFactory() {
        return ecmsConsumerFactory(Decision.class);
    }

    /** Kafka Listener Container Factory */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Decision> kafkaGovesbDecisionListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Decision> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(govesbDecisionConsumerFactory());
        return factory;
    }

    /**
     * JSON consumer factory that tolerates unknown fields and enum case, ignores the producer's
     * __TypeId__ header, and logs and skips records that cannot be deserialized instead of blocking the partition.
     */
    private <T> ConsumerFactory<String, T> ecmsConsumerFactory(Class<T> targetType) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);

        JsonDeserializer<T> jsonDeserializer = new JsonDeserializer<>(targetType, objectMapper);
        jsonDeserializer.addTrustedPackages("*");
        jsonDeserializer.setUseTypeMapperForKey(false);
        jsonDeserializer.setUseTypeHeaders(false);

        ErrorHandlingDeserializer<T> deserializer = new ErrorHandlingDeserializer<>(jsonDeserializer);

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "stakeholder-service-group");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, deserializer);

        return new DefaultKafkaConsumerFactory<>(config, new StringDeserializer(), deserializer);
    }
}
