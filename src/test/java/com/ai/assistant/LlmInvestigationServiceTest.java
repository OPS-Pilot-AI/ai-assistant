package com.ai.assistant;

import static org.junit.jupiter.api.Assertions.*;

import com.ai.assistant.service.investigation.LlmInvestigationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;

class LlmInvestigationServiceTest {
    @SuppressWarnings("unchecked")
    @Test void providerNotConfiguredReturnsControlledFailure(){
        ObjectProvider<ChatModel> provider=Mockito.mock(ObjectProvider.class);
        Mockito.when(provider.getIfAvailable()).thenReturn(null);
        LlmInvestigationService service=new LlmInvestigationService(provider,new ObjectMapper(),false);
        assertThrows(LlmInvestigationService.ProviderNotConfiguredException.class,
                ()->service.investigate("prompt",UUID.randomUUID()));
    }
}
