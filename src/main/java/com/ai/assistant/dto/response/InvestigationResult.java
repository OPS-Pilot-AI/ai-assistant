package com.ai.assistant.dto.response;

import java.util.List;
import java.util.UUID;

public record InvestigationResult(UUID ticketId, String summary, String category,
                                  List<ProbableCause> probableCauses,
                                  List<String> recommendedActions,
                                  List<Evidence> evidence,
                                  boolean insufficientInformation) {
    public record ProbableCause(String cause,String reasoning,String confidence) {}
    public record Evidence(String documentName,int chunkIndex,String supportingText) {}
}
