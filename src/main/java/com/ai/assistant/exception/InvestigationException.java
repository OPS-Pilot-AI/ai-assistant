package com.ai.assistant.exception;

public class InvestigationException extends RuntimeException {
    public InvestigationException(String message){super(message);}
    public InvestigationException(String message,Throwable cause){super(message,cause);}
}
