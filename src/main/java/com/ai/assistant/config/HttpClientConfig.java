package com.ai.assistant.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfig {
    @Bean
    public RestClient knowledgeRestClient(@Value("${ai.knowledge.base-url:http://localhost:8082}") String baseUrl,
                                         @Value("${ai.knowledge.connect-timeout-ms:3000}") int connectTimeout,
                                         @Value("${ai.knowledge.response-timeout-ms:10000}") int responseTimeout){
        SimpleClientHttpRequestFactory requestFactory=new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeout));
        requestFactory.setReadTimeout(Duration.ofMillis(responseTimeout));
        return RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }
}
