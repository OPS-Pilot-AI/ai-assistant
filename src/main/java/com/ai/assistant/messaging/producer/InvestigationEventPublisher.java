package com.ai.assistant.messaging.producer;

import com.ai.assistant.messaging.event.InvestigationCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InvestigationEventPublisher {
    public static final String TOPIC="opspilot.investigation.completed";
    private static final Logger log=LoggerFactory.getLogger(InvestigationEventPublisher.class);
    private final KafkaTemplate<String,InvestigationCompletedEvent> kafkaTemplate;
    public InvestigationEventPublisher(KafkaTemplate<String,InvestigationCompletedEvent> kafkaTemplate){this.kafkaTemplate=kafkaTemplate;}

    public void publish(InvestigationCompletedEvent event){
        kafkaTemplate.send(TOPIC,event.ticketId().toString(),event).whenComplete((result,ex)->{
            if(ex!=null) log.error("Investigation event publish failed: eventId={}, investigationId={}, ticketId={}",event.eventId(),event.investigationId(),event.ticketId(),ex);
            else log.info("Investigation event published: eventId={}, investigationId={}, ticketId={}",event.eventId(),event.investigationId(),event.ticketId());
        });
    }
}
