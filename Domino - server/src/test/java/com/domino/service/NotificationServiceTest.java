package com.domino.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    public void sendJobProgress_ShouldSendToCorrectTopic() {
        String jobId = "test-job-123";
        String status = "RUNNING";
        int progress = 50;
        String message = "Processing...";

        notificationService.sendJobProgress(jobId, status, progress, message);

        verify(messagingTemplate).convertAndSend(eq("/topic/jobs/" + jobId), any(Map.class));
    }
}
