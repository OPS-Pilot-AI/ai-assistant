package com.ai.assistant.service.investigation;

import com.ai.assistant.client.KnowledgeSearchDtos.SearchData;
import com.ai.assistant.dto.response.InvestigationResponse;
import com.ai.assistant.dto.response.InvestigationResult;
import com.ai.assistant.entity.Investigation;
import com.ai.assistant.entity.ProcessingStatus;
import com.ai.assistant.exception.InvestigationException;
import com.ai.assistant.messaging.event.InvestigationCompletedEvent;
import com.ai.assistant.messaging.event.TicketCreatedEvent;
import com.ai.assistant.messaging.producer.InvestigationEventPublisher;
import com.ai.assistant.repository.InvestigationRepository;
import com.ai.assistant.service.prompt.RagPromptBuilder;
import com.ai.assistant.service.rag.KnowledgeRetrievalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvestigationOrchestrator {
    private final InvestigationRepository repository;
    private final KnowledgeRetrievalService knowledge;
    private final RagPromptBuilder promptBuilder;
    private final LlmInvestigationService llm;
    private final InvestigationEventPublisher publisher;
    private final ObjectMapper objectMapper;

    public InvestigationOrchestrator(InvestigationRepository repository,KnowledgeRetrievalService knowledge,
                                     RagPromptBuilder promptBuilder,LlmInvestigationService llm,
                                     InvestigationEventPublisher publisher,ObjectMapper objectMapper){
        this.repository=repository;this.knowledge=knowledge;this.promptBuilder=promptBuilder;
        this.llm=llm;this.publisher=publisher;this.objectMapper=objectMapper;
    }

    @Transactional
    public InvestigationResponse process(TicketCreatedEvent event){
        validate(event);
        var existing=repository.findByEventId(event.eventId());
        if(existing.isPresent()) return toResponse(existing.get(),null);

        Investigation investigation=new Investigation();
        investigation.setTicketId(event.ticketId());investigation.setEventId(event.eventId());investigation.setProcessingStatus(ProcessingStatus.RECEIVED);
        try{investigation=repository.saveAndFlush(investigation);}catch(DataIntegrityViolationException ex){
            return repository.findByEventId(event.eventId()).map(i->toResponse(i,null)).orElseThrow(()->ex);
        }

        investigation.setProcessingStatus(ProcessingStatus.PROCESSING);
        try {
            String query=event.title()+" "+event.description();
            SearchData search=knowledge.retrieve(query);
            String prompt=promptBuilder.build(event,search.results()==null?java.util.List.of():search.results());
            InvestigationResult result=llm.investigate(prompt,event.ticketId());
            investigation.setSummary(result.summary());
            investigation.setResultJson(objectMapper.writeValueAsString(result));
            investigation.setProcessingStatus(ProcessingStatus.COMPLETED);
            investigation.setFailureReason(null);
            investigation=repository.saveAndFlush(investigation);

            InvestigationCompletedEvent completion=new InvestigationCompletedEvent(UUID.randomUUID(),"INVESTIGATION_COMPLETED",
                    event.ticketId(),investigation.getId(),"COMPLETED",Instant.now());
            publisher.publish(completion);
            return toResponse(investigation,result);
        } catch(LlmInvestigationService.ProviderNotConfiguredException|LlmInvestigationService.InvalidLlmResponseException ex){
            return fail(investigation,"Permanent investigation failure: "+ex.getMessage());
        } catch(Exception ex){
            throw new InvestigationException("Investigation processing failed: "+ex.getMessage(),ex);
        }
    }

    private InvestigationResponse fail(Investigation investigation,String reason){
        investigation.setProcessingStatus(ProcessingStatus.FAILED);investigation.setFailureReason(reason);investigation=repository.save(investigation);
        return toResponse(investigation,null);
    }

    public InvestigationResponse analyzeByTicket(UUID ticketId){
        var active=repository.findTopByTicketIdOrderByCreatedAtDesc(ticketId);
        if(active.isPresent()&&(active.get().getProcessingStatus()==ProcessingStatus.RECEIVED||active.get().getProcessingStatus()==ProcessingStatus.PROCESSING))
            throw new InvestigationException("An investigation is already active for ticket "+ticketId);
        TicketCreatedEvent event=new TicketCreatedEvent(UUID.randomUUID(),"TICKET_CREATED",1,Instant.now(),ticketId,
                "Manual ticket analysis","Analyze support ticket "+ticketId,"OTHER","MEDIUM","OPEN");
        return process(event);
    }

    @Transactional(readOnly=true)
    public InvestigationResponse getByTicket(UUID ticketId){
        Investigation investigation=repository.findTopByTicketIdOrderByCreatedAtDesc(ticketId)
                .orElseThrow(() -> new InvestigationException("No investigation found for ticket "+ticketId));
        InvestigationResult result=null;
        if(investigation.getResultJson()!=null){try{result=objectMapper.readValue(investigation.getResultJson(),InvestigationResult.class);}catch(Exception ignored){}}
        return toResponse(investigation,result);
    }

    private void validate(TicketCreatedEvent event){
        if(event==null||event.eventId()==null||event.ticketId()==null||event.eventType()==null||!"TICKET_CREATED".equals(event.eventType())
                ||event.title()==null||event.title().isBlank()||event.description()==null||event.description().isBlank())
            throw new com.ai.assistant.exception.InvalidTicketEventException("Invalid ticket-created event");
    }

    private InvestigationResponse toResponse(Investigation i,InvestigationResult result){
        return new InvestigationResponse(i.getId(),i.getTicketId(),i.getEventId(),i.getSummary(),result,
                i.getProcessingStatus(),i.getFailureReason(),i.getCreatedAt(),i.getUpdatedAt());
    }
}
