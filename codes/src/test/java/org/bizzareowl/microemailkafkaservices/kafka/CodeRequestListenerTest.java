package org.bizzareowl.microemailkafkaservices.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class CodeRequestListenerTest {

    @Mock
    KafkaConsumer<String, String> kafkaConsumer;

    @Mock
    KafkaProducer<String, String> kafkaProducer;

    @Test
    void pollWithValidMessagesShouldGenerateCodeForEmail() {

        Mockito.when(kafkaConsumer.poll(Mockito.any())).thenReturn(new ConsumerRecords<>(
                Map.of(new TopicPartition("code-request", 0),
                        List.of(new ConsumerRecord<>("code-request", 0, 0, "email", "email"))
                ),
                Map.of()
        ));

        CodeRequestListener codeRequestListener = new CodeRequestListener(kafkaConsumer, kafkaProducer);

        codeRequestListener.poll();

        Mockito.verify(kafkaConsumer, Mockito.times(1)).poll(Mockito.any());
        Mockito.verify(kafkaProducer, Mockito.times(1)).send(Mockito.any());
        Mockito.verify(kafkaConsumer, Mockito.times(1)).commitSync();

    }

}
