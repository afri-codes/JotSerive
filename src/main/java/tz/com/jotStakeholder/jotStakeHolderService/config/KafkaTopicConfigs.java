package tz.com.jotStakeholder.jotStakeHolderService.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfigs {

    @Bean
    public NewTopic caseFiledTopic() {
        return TopicBuilder.name("case-filed-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic caseBillCostTopic() {
        return TopicBuilder.name("case-bill-cost-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic appealTribunalTopic() {
        return TopicBuilder.name("case-appeal-tribunal-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic firstInstanceTopic() {
        return TopicBuilder.name("case-first-instance-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic subsequentTopic() {
        return TopicBuilder.name("case-subsequent-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic appealTopic() {
        return TopicBuilder.name("case-appeal-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic applicationTopic() {
        return TopicBuilder.name("case-application-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbPushUpdatesTopic() {
        return TopicBuilder
                .name("govesb-push-update-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbPushDecisionProceedingTopic() {
        return TopicBuilder
                .name("govesb-push-decision-proceeding-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesCoabPushNoticeDetailsTopic() {
        return TopicBuilder
                .name("govesb-coa-push-notice-details-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbCoaPushUpdatesDetailsTopic() {
        return TopicBuilder
                .name("govesb-coa-push-update-details-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbCoaCivilDecisionDetailsTopic() {
        return TopicBuilder
                .name("govesb-coa-push-decision-details-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbHighCourtAdmittedResponseTopic() {
        return TopicBuilder
                .name("govesb-push-hight-court-admitted-response-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean
    public NewTopic govesbHighCourtAssignmentTopic() {
        return TopicBuilder
                .name("govesb-push-hight-court-assignment-topic")
                .partitions(3)
                .replicas(2)
                .build();
    }

    @Bean NewTopic gateWayOutBoxTopic() {
        return TopicBuilder.name("outbox-gateway-events")
                .partitions(3)
                .replicas(2)
                .build();
    }
}
