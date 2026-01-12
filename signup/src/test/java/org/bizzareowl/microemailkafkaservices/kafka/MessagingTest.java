package org.bizzareowl.microemailkafkaservices.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.condition.EmbeddedKafkaCondition;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@EmbeddedKafka(topics = { MessagingTest.CODE_REQUEST_TOPIC, MessagingTest.CODE_RESPONSE_TOPIC })
public class MessagingTest {

    public static final String CODE_REQUEST_TOPIC = "code-request";
    public static final String CODE_RESPONSE_TOPIC = "code-response";
    public static EmbeddedKafkaBroker embeddedKafka;

    @BeforeAll
    public static void setUp() {
        embeddedKafka = EmbeddedKafkaCondition.getBroker();
    }

    @Test
    public void produceConsume() throws Exception {
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(embeddedKafka, "requests", true);
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        DefaultKafkaConsumerFactory<String, String> cf = new DefaultKafkaConsumerFactory<>(consumerProps);
        ContainerProperties containerProperties = new ContainerProperties(CODE_RESPONSE_TOPIC);
        KafkaMessageListenerContainer<String, String> container = new KafkaMessageListenerContainer<>(cf, containerProperties);
        final BlockingQueue<ConsumerRecord<String, String>> records = new LinkedBlockingQueue<>();

        container.setupMessageListener((MessageListener<String, String>) records::add);

        container.setBeanName("templateTests");
        container.start();
        ContainerTestUtils.waitForAssignment(container, embeddedKafka.getPartitionsPerTopic());

        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafka);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        ProducerFactory<String, String> pf = new DefaultKafkaProducerFactory<>(producerProps);
        KafkaTemplate<String, String> templateForRequest = new KafkaTemplate<>(pf);

        Map<String, Object> producerPropsForResponse = KafkaTestUtils.producerProps(embeddedKafka);
        producerPropsForResponse.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerPropsForResponse.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        ProducerFactory<String, String> pfr = new DefaultKafkaProducerFactory<>(producerPropsForResponse);
        KafkaTemplate<String, String> templateForResponse = new KafkaTemplate<>(pfr);

        CodesForEmailsRequestSender sender = new CodesForEmailsRequestSender(templateForRequest);
        sender.send("email");

        templateForResponse.send(new ProducerRecord<>(CODE_RESPONSE_TOPIC, "email", "11111"));

        Assertions.assertEquals("11111", records.poll(10, TimeUnit.SECONDS).value());
    }

}
