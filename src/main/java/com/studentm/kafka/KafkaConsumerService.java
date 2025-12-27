package com.studentm.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    @KafkaListener(topics = "student-events", groupId = "student-group")
    public void consumeStudentEvents(Map<String, Object> message) {
        String eventType = (String) message.get("eventType");
        Map<String, Object> data = (Map<String, Object>) message.get("data");
        logger.info("收到学生事件: {}, 数据: {}", eventType, data);

        // 这里可以添加业务逻辑，比如发送邮件通知、更新缓存等
        switch (eventType) {
            case "STUDENT_CREATED":
                handleStudentCreated(data);
                break;
            case "STUDENT_UPDATED":
                handleStudentUpdated(data);
                break;
            case "STUDENT_DELETED":
                handleStudentDeleted(data);
                break;
            default:
                logger.warn("未知的事件类型: {}", eventType);
        }
    }

    @KafkaListener(topics = "system-logs", groupId = "student-group")
    public void consumeSystemLogs(Map<String, Object> log) {
        String level = (String) log.get("level");
        String message = (String) log.get("message");

        switch (level) {
            case "ERROR":
                logger.error("系统错误: {}", message);
                break;
            case "WARN":
                logger.warn("系统警告: {}", message);
                break;
            case "INFO":
                logger.info("系统信息: {}", message);
                break;
            default:
                logger.debug("系统日志: {}", message);
        }
    }

    private void handleStudentCreated(Map<String, Object> data) {
        logger.info("处理学生创建事件: 学号={}, 姓名={}",
                data.get("studentNumber"), data.get("name"));
    }

    private void handleStudentUpdated(Map<String, Object> data) {
        logger.info("处理学生更新事件: ID={}, 学号={}",
                data.get("id"), data.get("studentNumber"));
    }

    private void handleStudentDeleted(Map<String, Object> data) {
        logger.info("处理学生删除事件: ID={}, 姓名={}",
                data.get("id"), data.get("name"));
    }
}
