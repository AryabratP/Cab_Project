package com.cabbooking.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
@RestController
public class NotificationServiceApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Notification Service starting on port 8083...");
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // Health Check & Manual Test
    @GetMapping("/test-notification")
    public String test(@RequestParam(defaultValue = "Sample Kafka Message") String message) {
        System.out.println("🔔 Manual test triggered: " + message);
        broadcast("MANUAL_TEST", Map.of("content", message));
        return "Notification sent successfully!";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Notification Service is ACTIVE";
    }

    // Kafka Listeners
    @KafkaListener(topics = "ride-events", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeRide(Map<String, Object> message) {
        System.out.println("📥 Kafka Ride Event: " + message);
        broadcast("Ride Update", message);
    }

    @KafkaListener(topics = "payment-events", groupId = "${spring.kafka.consumer.group-id}")
    public void consumePayment(Map<String, Object> message) {
        System.out.println("📥 Kafka Payment Event: " + message);
        broadcast("Payment Update", message);
    }

    private void broadcast(String title, Object data) {
        Map<String, Object> payload = Map.of(
            "title", title,
            "data", data,
            "timestamp", System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/system-notifications", payload);
    }
}
