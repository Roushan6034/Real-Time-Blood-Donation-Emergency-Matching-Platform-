package com.bloodmatch.notification;

import com.bloodmatch.config.RabbitMQConfig;
import com.bloodmatch.dto.request.EmergencyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.EMERGENCY_QUEUE)
    public void consumeMessage(EmergencyEvent event) {
        log.info("==== ASYNC NOTIFICATION TRIGGERED ====");
        log.info("Sending SMS to {} at {}", event.getDonorName(), event.getDonorPhone());
        log.info("Message: 'URGENT: {} needs {} blood. You are {}km away. Please respond!'", 
                event.getHospitalName(), 
                event.getRequiredBloodGroup(), 
                event.getDistanceKm());
        log.info("======================================");

        emailService.sendEmergencyEmail(event);
    }
}
