package org.bizzareowl.microemailkafkaservices.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.IntegerSerializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.bizzareowl.microemailkafkaservices.kafka.CodesForEmailsRequestSender;
import org.bizzareowl.microemailkafkaservices.kafka.CodesForEmailsResponseListener;
import org.bizzareowl.microemailkafkaservices.security.CodesForEmailRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableKafka
public class KafkaConfig {

    @Bean
    public ProducerFactory<String, String> producerFactory(@Value("${application.bootstrap-server}") String bootstrapServer) {
        return new DefaultKafkaProducerFactory<>(producerConfigs(bootstrapServer));
    }

    public Map<String, Object> producerConfigs(String bootstrapServer) {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return props;
    }

    public Map<String, Object> consumerConfigs(String bootstrapServer) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "code-responses");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        return props;
    }

    @Bean
    public KafkaTemplate<String, String> stringTemplate(ProducerFactory<String, String> pf) {
        return new KafkaTemplate<>(pf);
    }

    @Bean
    public DefaultKafkaConsumerFactory<String, String> defaultKafkaConsumerFactory(@Value("${application.bootstrap-server}") String bootstrapServer) {
        return new DefaultKafkaConsumerFactory<>(consumerConfigs(bootstrapServer));
    }

    @Bean
    public MessageListener<String, String> messageListener(CodesForEmailRepository codesForEmailRepository) {
        return new CodesForEmailsResponseListener(codesForEmailRepository);
    }

    @Bean
    public ContainerProperties containerProperties(MessageListener<String, String> messageListener) {
        ContainerProperties containerProperties = new ContainerProperties("code-response");
        containerProperties.setMessageListener(messageListener);
        return containerProperties;
    }

    @Bean
    public KafkaMessageListenerContainer<String, String> kafkaMessageListenerContainer(DefaultKafkaConsumerFactory<String, String> cf, ContainerProperties containerProperties) {
        return new KafkaMessageListenerContainer<>(cf, containerProperties);
    }

    @Bean
    public CodesForEmailsRequestSender codesForEmailsRequestSender(KafkaTemplate<String, String> kafkaTemplate) {
        return new CodesForEmailsRequestSender(kafkaTemplate);
    }

}
