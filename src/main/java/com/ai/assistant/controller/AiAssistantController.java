package com.ai.assistant.controller;

import com.ai.assistant.dto.response.ApiResponse;
import com.ai.assistant.dto.response.InvestigationResponse;
import com.ai.assistant.service.investigation.InvestigationOrchestrator;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/investigations")
public class AiAssistantController {
    private final InvestigationOrchestrator orchestrator;

    public AiAssistantController(InvestigationOrchestrator orchestrator) { this.orchestrator = orchestrator; }

    @GetMapping("/{ticketId}")
    public ApiResponse<InvestigationResponse> get(@PathVariable UUID ticketId) {
        return ApiResponse.ok("Investigation retrieved", orchestrator.getByTicket(ticketId));
    }

    @PostMapping("/{ticketId}/analyze")
    public ResponseEntity<ApiResponse<InvestigationResponse>> analyze(@PathVariable UUID ticketId) {
        InvestigationResponse response = orchestrator.analyzeByTicket(ticketId);
        HttpStatus status = response.processingStatus().equals(com.ai.assistant.entity.ProcessingStatus.COMPLETED)
                ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(ApiResponse.ok("Investigation requested", response));
    }
}
