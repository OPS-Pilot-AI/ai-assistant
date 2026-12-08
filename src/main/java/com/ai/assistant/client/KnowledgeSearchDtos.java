package com.ai.assistant.client;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class KnowledgeSearchDtos {
    public record SearchRequest(String query, int topK) {}
    public record SearchResult(UUID documentId, String documentName, int chunkIndex,
                               String content, double similarityScore) {}
    public record SearchData(String query, List<SearchResult> results) {}
    public record KnowledgeResponse(boolean success, String message, SearchData data, Instant timestamp) {}
}
