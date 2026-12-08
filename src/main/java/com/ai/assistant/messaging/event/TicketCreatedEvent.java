package com.ai.assistant.messaging.event;

import java.time.Instant;
import java.util.UUID;

public record TicketCreatedEvent(UUID eventId, String eventType, int eventVersion, Instant occurredAt,
                                 UUID ticketId, String title, String description,
                                 String category, String priority, String status) {}
