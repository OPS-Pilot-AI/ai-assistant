package com.ai.assistant.messaging.event;

import java.time.Instant;
import java.util.UUID;

public record InvestigationCompletedEvent(UUID eventId, String eventType, UUID ticketId,
                                          UUID investigationId, String processingStatus, Instant occurredAt) {}
