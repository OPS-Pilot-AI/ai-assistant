package com.ai.assistant.client;

import com.ai.assistant.client.KnowledgeSearchDtos.*;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class KnowledgeClient {
    private final RestClient restClient;

    public KnowledgeClient(RestClient knowledgeRestClient) { this.restClient=knowledgeRestClient; }

    public SearchData search(String query,int topK) {
        KnowledgeResponse response=restClient.post().uri("/api/v1/knowledge/search")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new SearchRequest(query,topK))
                .retrieve().body(KnowledgeResponse.class);
        if(response==null||!response.success()||response.data()==null)
            throw new KnowledgeRetrievalException("Knowledge Service returned an invalid search response");
        return response.data();
    }

    public static class KnowledgeRetrievalException extends RuntimeException {
        public KnowledgeRetrievalException(String message){super(message);} 
        public KnowledgeRetrievalException(String message,Throwable cause){super(message,cause);}
    }
}
