CREATE TABLE investigation (
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL,
    event_id UUID NOT NULL UNIQUE,
    summary TEXT,
    result_json JSONB,
    processing_status VARCHAR(30) NOT NULL,
    failure_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_investigation_ticket_id ON investigation(ticket_id);
CREATE INDEX idx_investigation_status ON investigation(processing_status);
