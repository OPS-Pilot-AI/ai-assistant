package com.ai.assistant.service.rag;

import com.ai.assistant.client.KnowledgeClient;
import com.ai.assistant.client.KnowledgeSearchDtos.SearchData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeRetrievalService {
    private final KnowledgeClient knowledgeClient;
    private final int topK;

    public KnowledgeRetrievalService(KnowledgeClient knowledgeClient,
                                     @Value("${ai.knowledge.top-k:5}") int topK){this.knowledgeClient=knowledgeClient;this.topK=topK;}

    public SearchData retrieve(String query){return knowledgeClient.search(query,topK);}
}
