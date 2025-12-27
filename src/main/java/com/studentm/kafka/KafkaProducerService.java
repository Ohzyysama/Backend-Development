package com.studentm.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void sendStudentEvent(String eventType, Map<String, Object> data) {
        Map<String, Object> message = Map.of(
                "eventType", eventType,
                "data", data,
                "timestamp", System.currentTimeMillis()
        );
        kafkaTemplate.send("student-events", eventType, message);
    }

    public void sendSystemLog(String level, String message, Map<String, Object> context) {
        Map<String, Object> log = Map.of(
                "level", level,
                "message", message,
                "context", context,
                "timestamp", System.currentTimeMillis()
        );
        kafkaTemplate.send("system-logs", level, log);
    }
}
