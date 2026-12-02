package com.ai.assistant.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class AiAssistantController {
	
	private ChatClient chatClient;
	
	public AiAssistantController(OllamaChatModel chatModel) {
		this.chatClient = ChatClient.create(chatModel);
	}

	@GetMapping("/{message}")
	public ResponseEntity<String> getAnswer(@PathVariable String message) {
		ChatResponse response = chatClient.prompt(message)
									.call()
									.chatResponse();
		System.out.println("Model: " + response.getMetadata().getModel());
		String res = response.getResult().getOutput().getText();
		return ResponseEntity.ok(res);
	}
	
	

}
