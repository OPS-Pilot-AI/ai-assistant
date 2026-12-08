package com.ai.assistant.dto.response;

import com.ai.assistant.entity.ProcessingStatus;
import java.time.Instant;
import java.util.UUID;

public record InvestigationResponse(UUID id, UUID ticketId, UUID eventId, String summary,
                                    Object result, ProcessingStatus processingStatus,
                                    String failureReason, Instant createdAt, Instant updatedAt) {}
