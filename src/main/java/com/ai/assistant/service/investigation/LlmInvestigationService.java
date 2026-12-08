package com.ai.assistant.service.investigation;

import com.ai.assistant.dto.response.InvestigationResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LlmInvestigationService {
    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;
    private final boolean enabled;

    public LlmInvestigationService(ObjectProvider<ChatModel> chatModels,
                                   ObjectMapper objectMapper,
                                   @Value("${ai.llm.enabled:false}") boolean enabled) {
        this.chatModel=chatModels.getIfAvailable();
        this.objectMapper=objectMapper;
        this.enabled=enabled;
    }

    public InvestigationResult investigate(String prompt, java.util.UUID ticketId) {
        if(!enabled||chatModel==null)
            throw new ProviderNotConfiguredException("LLM provider is not configured. Set AI_LLM_ENABLED=true and configure the Ollama base URL/model.");
        try {
            ChatResponse response=chatModel.call(new Prompt(prompt));
            String text=response.getResult().getOutput().getText();
            InvestigationResult result=objectMapper.readValue(text,InvestigationResult.class);
            validate(result,ticketId);
            return result;
        } catch(ProviderNotConfiguredException ex){throw ex;}
        catch(Exception ex){throw new InvalidLlmResponseException("LLM returned invalid or unavailable output",ex);}
    }

    private void validate(InvestigationResult result,java.util.UUID ticketId){
        if(result==null||result.ticketId()==null||!ticketId.equals(result.ticketId())
                ||result.summary()==null||result.summary().isBlank()
                ||result.category()==null||result.category().isBlank()
                ||result.probableCauses()==null||result.recommendedActions()==null||result.evidence()==null)
            throw new InvalidLlmResponseException("LLM output failed structured validation",null);
        for(InvestigationResult.ProbableCause cause:result.probableCauses()){
            if(cause.cause()==null||cause.reasoning()==null||cause.confidence()==null
                    ||!java.util.Set.of("LOW","MEDIUM","HIGH").contains(cause.confidence()))
                throw new InvalidLlmResponseException("LLM probable-cause validation failed",null);
        }
        if(!java.util.List.of("PAYMENT","DATABASE","API","DEPLOYMENT","NETWORK","OTHER").contains(result.category()))
            throw new InvalidLlmResponseException("LLM category validation failed",null);
    }

    public static class ProviderNotConfiguredException extends RuntimeException {
        public ProviderNotConfiguredException(String message){super(message);}
    }
    public static class InvalidLlmResponseException extends RuntimeException {
        public InvalidLlmResponseException(String message,Throwable cause){super(message,cause);}
    }
}
