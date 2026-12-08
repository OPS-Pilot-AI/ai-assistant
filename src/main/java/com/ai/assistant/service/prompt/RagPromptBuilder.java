package com.ai.assistant.service.prompt;

import com.ai.assistant.client.KnowledgeSearchDtos.SearchResult;
import com.ai.assistant.messaging.event.TicketCreatedEvent;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RagPromptBuilder {
    public String build(TicketCreatedEvent ticket,List<SearchResult> results) {
        StringBuilder evidence=new StringBuilder();
        if(results.isEmpty()) evidence.append("No retrieved knowledge evidence was available.");
        for(SearchResult r:results){
            evidence.append("[Document: ").append(r.documentName()).append(", chunkIndex: ").append(r.chunkIndex()).append("]\n")
                    .append(r.content()).append("\n");
        }
        return """
You are an enterprise application support investigator. Use only the supplied ticket information and retrieved knowledge below.
Do not invent logs, errors, root causes, system events or citations.
Clearly distinguish evidence from hypotheses. State insufficientInformation=true when evidence is insufficient.
Recommended actions may be recommendations only; never claim an action was performed.
Never output arbitrary SQL or executable shell commands.
Return valid JSON only matching this schema:
{"ticketId":"UUID","summary":"...","category":"...","probableCauses":[{"cause":"...","reasoning":"...","confidence":"LOW|MEDIUM|HIGH"}],"recommendedActions":["..."],"evidence":[{"documentName":"...","chunkIndex":0,"supportingText":"..."}],"insufficientInformation":false}

Ticket:
ticketId=%s
title=%s
description=%s
category=%s
priority=%s
status=%s

Retrieved evidence:
%s
""".formatted(ticket.ticketId(),ticket.title(),ticket.description(),ticket.category(),ticket.priority(),ticket.status(),evidence);
    }
}
