package com.hireflow.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.hireflow.config.RabbitMQConfig;

@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publish(HireFlowEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, event.getEventType(), event);
            log.info("Published event [{}] project={} milestone={}",
                    event.getEventType(), event.getProjectId(), event.getMilestoneId());
        } catch (Exception e) {
            log.error("Failed to publish event [{}]: {}", event.getEventType(), e.getMessage());
        }
    }
}
