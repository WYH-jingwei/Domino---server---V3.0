package com.domino.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendJobProgress(String jobId, String status, int progress, String message) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("jobId", jobId);
            payload.put("status", status);
            payload.put("progress", progress);
            payload.put("message", message);
            
            messagingTemplate.convertAndSend("/topic/jobs/" + jobId, payload);
            logger.debug("Sent progress update for job {}: {}% - {}", jobId, progress, status);
        } catch (Exception e) {
            logger.error("Failed to send progress update", e);
        }
    }
}
