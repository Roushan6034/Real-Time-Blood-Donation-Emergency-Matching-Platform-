package com.bloodmatch.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendHospitalUpdate(Long hospitalId, String message) {
        String destination = "/topic/hospitals/" + hospitalId;
        log.info("Sending WebSocket notification to {}: {}", destination, message);
        messagingTemplate.convertAndSend(destination, message);
    }
}
