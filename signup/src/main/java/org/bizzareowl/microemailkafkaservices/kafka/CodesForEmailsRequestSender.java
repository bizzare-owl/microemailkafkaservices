package org.bizzareowl.microemailkafkaservices.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;

@RequiredArgsConstructor
public class CodesForEmailsRequestSender {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void send(String email) {
        kafkaTemplate.send("code-request", email);
    }

}
