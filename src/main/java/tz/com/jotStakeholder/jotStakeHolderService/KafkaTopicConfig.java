package tz.com.jotStakeholder.jotStakeHolderService;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

//    @Bean
//    public NewTopic caseFiledTopic() {
//        return new NewTopic("case-filed-topic", 3, (short) 1); // 3 partitions, replication factor 1
//    }
//
//    @Bean
//    public NewTopic admissionStatusTopic() {
//        return new NewTopic("admission-status-topic", 3, (short) 1);
//    }
//
//    @Bean
//    public NewTopic applicationTopic(){
//        return new NewTopic("case-application-topic", 3, (short) 1);
//    }


//    @Bean
//    public NewTopic caseFiledTopic() {
//        return TopicBuilder.name("case-filed-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }

//    @Bean
//    public NewTopic caseBillCostTopic() {
//        return TopicBuilder.name("case-bill-cost-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
//
//    @Bean
//    public NewTopic appealTribunalTopic() {
//        return TopicBuilder.name("case-appeal-tribunal-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
//
//    @Bean
//    public NewTopic firstInstanceTopic() {
//        return TopicBuilder.name("case-first-instance-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
//
//    @Bean
//    public NewTopic subsequentTopic() {
//        return TopicBuilder.name("case-subsequent-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
//
//    @Bean
//    public NewTopic appealTopic() {
//        return TopicBuilder.name("case-appeal-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
//
//    @Bean
//    public NewTopic applicationTopic() {
//        return TopicBuilder.name("case-application-topic")
//                .partitions(3)
//                .replicas(2)
//                .build();
//    }
}
