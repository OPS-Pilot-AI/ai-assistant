package com.ai.assistant;

import static org.junit.jupiter.api.Assertions.*;

import com.ai.assistant.entity.Investigation;
import com.ai.assistant.entity.ProcessingStatus;
import com.ai.assistant.repository.InvestigationRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers(disabledWithoutDocker=true)
class InvestigationRepositoryTest {
    @Container static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("pgvector/pgvector:pg17");
    @DynamicPropertySource static void props(DynamicPropertyRegistry r){r.add("spring.datasource.url",postgres::getJdbcUrl);r.add("spring.datasource.username",postgres::getUsername);r.add("spring.datasource.password",postgres::getPassword);}
    @Autowired InvestigationRepository repository;

    @Test void persistsInvestigation(){
        Investigation i=new Investigation();i.setTicketId(UUID.randomUUID());i.setEventId(UUID.randomUUID());i.setProcessingStatus(ProcessingStatus.RECEIVED);
        Investigation saved=repository.saveAndFlush(i);
        assertTrue(repository.findByEventId(saved.getEventId()).isPresent());
    }
}
