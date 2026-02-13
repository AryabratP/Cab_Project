package com.cabbooking.bookingservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.cabbooking.bookingservice.config.KafkaConfig;

import java.util.HashMap;
import java.util.Map;

@Service
public class RideEventProducer {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendRideEvent(String eventType, Object data) {
        Map<String, Object> message = new HashMap<>();
        message.put("eventType", eventType);
        message.put("data", data);
        message.put("timestamp", System.currentTimeMillis());

        try {
            kafkaTemplate.send(KafkaConfig.RIDE_TOPIC, eventType, message);
            System.out.println("KAFKA_SUCCESS: Produced [" + eventType + "] event");
        } catch (Exception e) {
            System.err.println("KAFKA_ERROR: Failed to produce [" + eventType + "]: " + e.getMessage());
        }
    }
}
