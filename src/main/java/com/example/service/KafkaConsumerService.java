package com.example.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Example consumer that prints out messages. Replace with business logic as needed.
 */
@Service
public class KafkaConsumerService {

    @KafkaListener(topics = "school-topic", groupId = "school-group")
    public void consume(String message) {
        System.out.println("📩 Kafka Consumer: Received message -> " + message);
    }
}

