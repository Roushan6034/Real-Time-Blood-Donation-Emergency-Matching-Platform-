package com.bloodmatch.notification;

import com.bloodmatch.config.RabbitMQConfig;
import com.bloodmatch.dto.request.EmergencyEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendEmergencyNotification(EmergencyEvent event) {
        log.info("Publishing emergency notification event to queue for donor: {}", event.getDonorName());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event);
    }
}
