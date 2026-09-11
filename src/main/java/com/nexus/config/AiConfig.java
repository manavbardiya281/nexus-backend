package com.nexus.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Simple AI configuration: expose a RestTemplate or WebClient and provider properties.
 * Replace or extend with a proper LLM client implementation.
 */
@Configuration
public class AiConfig {

    @Value("${ai.provider.url:}")
    private String aiProviderUrl;

    @Value("${ai.provider.key:}")
    private String aiProviderKey;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    public String getAiProviderUrl() { return aiProviderUrl; }
    public String getAiProviderKey() { return aiProviderKey; }
}
