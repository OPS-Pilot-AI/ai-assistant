package com.ai.assistant.repository;

import com.ai.assistant.entity.Investigation;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestigationRepository extends JpaRepository<Investigation,UUID> {
    Optional<Investigation> findByEventId(UUID eventId);
    Optional<Investigation> findTopByTicketIdOrderByCreatedAtDesc(UUID ticketId);
}
