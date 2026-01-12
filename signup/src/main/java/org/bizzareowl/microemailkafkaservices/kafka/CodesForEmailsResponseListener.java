package org.bizzareowl.microemailkafkaservices.kafka;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.bizzareowl.microemailkafkaservices.security.CodesForEmailRepository;
import org.springframework.kafka.listener.MessageListener;

@RequiredArgsConstructor
public class CodesForEmailsResponseListener implements MessageListener<String, String> {

    private final CodesForEmailRepository codesForEmailRepository;

    @Override
    public void onMessage(ConsumerRecord<String, String> data) {
        codesForEmailRepository.addCodeForEmail(data.key(), data.value());
    }
}
