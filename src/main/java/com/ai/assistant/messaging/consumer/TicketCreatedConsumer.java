package com.ai.assistant.messaging.consumer;

import com.ai.assistant.exception.InvalidTicketEventException;
import com.ai.assistant.messaging.event.TicketCreatedEvent;
import com.ai.assistant.service.investigation.InvestigationOrchestrator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class TicketCreatedConsumer {
    private static final Logger log=LoggerFactory.getLogger(TicketCreatedConsumer.class);
    private final InvestigationOrchestrator orchestrator;
    public TicketCreatedConsumer(InvestigationOrchestrator orchestrator){this.orchestrator=orchestrator;}

    @KafkaListener(topics="opspilot.ticket.created",groupId="opspilot-ai-investigator")
    public void consume(@Payload TicketCreatedEvent event,
                        @Header(KafkaHeaders.RECEIVED_KEY) String key){
        if(event==null||event.eventId()==null||event.ticketId()==null)
            throw new InvalidTicketEventException("Kafka ticket event is missing eventId or ticketId");
        log.info("Received ticket event: eventId={}, ticketId={}, key={}",event.eventId(),event.ticketId(),key);
        orchestrator.process(event);
    }
}
