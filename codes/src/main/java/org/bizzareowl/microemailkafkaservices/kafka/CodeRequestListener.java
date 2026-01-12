package org.bizzareowl.microemailkafkaservices.kafka;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoField;
import java.util.Collections;

@RequiredArgsConstructor
public class CodeRequestListener {

    private final KafkaConsumer<String, String> kafkaConsumer;
    private final KafkaProducer<String, String> kafkaProducer;

    private boolean isRunning = true;

    public void listen() {
        kafkaConsumer.subscribe(Collections.singletonList("code-request"));
        while (isRunning) {
            poll();
        }
    }

    public void poll() {
        ConsumerRecords<String, String> consumerRecords = kafkaConsumer.poll(Duration.ofMillis(Long.MAX_VALUE));
        consumerRecords.forEach(record -> {
            String code = "" + ((record.value().hashCode() + Instant.now().get(ChronoField.MILLI_OF_SECOND)) % 10000);
            System.out.println("Code for email [" + record.value() + "]: " + code);
            kafkaProducer.send(new ProducerRecord<>("code-response", record.value(), code));
            kafkaConsumer.commitSync();
        });
    }

    public void stop() {
        isRunning = false;
    }
}
