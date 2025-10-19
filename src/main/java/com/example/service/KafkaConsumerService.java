package com.example.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Example consumer that prints out messages. Replace with business logic as needed.
 */
@Service
public class KafkaConsumerService {

    @KafkaListener(topics = "${sms.topic}", groupId = "sms-group")
    public void listen(String message) {
        System.out.println("[Kafka Consumer] Received: " + message);
        // TODO: add processing logic (e.g. update DB, notify, etc.)
    }
}

