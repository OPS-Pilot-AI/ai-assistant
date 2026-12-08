package com.ai.assistant.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name="investigation", indexes={
 @Index(name="idx_investigation_ticket_id",columnList="ticket_id"),
 @Index(name="idx_investigation_status",columnList="processing_status")})
public class Investigation {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(name="ticket_id",nullable=false) private UUID ticketId;
    @Column(name="event_id",nullable=false,unique=true) private UUID eventId;
    @Column(columnDefinition="TEXT") private String summary;
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name="result_json",columnDefinition="jsonb") private String resultJson;
    @Enumerated(EnumType.STRING)
    @Column(name="processing_status",nullable=false,length=30) private ProcessingStatus processingStatus;
    @Column(name="failure_reason",columnDefinition="TEXT") private String failureReason;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;

    @PrePersist void onCreate(){Instant now=Instant.now();createdAt=now;updatedAt=now;}
    @PreUpdate void onUpdate(){updatedAt=Instant.now();}

    public UUID getId(){return id;} public UUID getTicketId(){return ticketId;} public void setTicketId(UUID v){ticketId=v;}
    public UUID getEventId(){return eventId;} public void setEventId(UUID v){eventId=v;}
    public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
    public String getResultJson(){return resultJson;} public void setResultJson(String v){resultJson=v;}
    public ProcessingStatus getProcessingStatus(){return processingStatus;} public void setProcessingStatus(ProcessingStatus v){processingStatus=v;}
    public String getFailureReason(){return failureReason;} public void setFailureReason(String v){failureReason=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
}
