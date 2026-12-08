package com.ai.assistant;

import static org.junit.jupiter.api.Assertions.*;

import com.ai.assistant.messaging.event.TicketCreatedEvent;
import com.ai.assistant.service.prompt.RagPromptBuilder;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RagPromptBuilderTest {
    @Test void promptIncludesTicketAndEvidenceRules(){
        TicketCreatedEvent event=new TicketCreatedEvent(UUID.randomUUID(),"TICKET_CREATED",1,Instant.now(),UUID.randomUUID(),"Payment 500","Endpoint failing","PAYMENT","HIGH","OPEN");
        String prompt=new RagPromptBuilder().build(event,List.of());
        assertTrue(prompt.contains("Use only the supplied ticket information"));
        assertTrue(prompt.contains("Never output arbitrary SQL"));
        assertTrue(prompt.contains("No retrieved knowledge evidence"));
    }
}
