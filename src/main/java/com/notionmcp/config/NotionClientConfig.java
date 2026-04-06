package com.notionmcp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class NotionClientConfig {

    @Bean
    public RestClient notionRestClient(NotionProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.getToken())
                .defaultHeader("Notion-Version", properties.getVersion())
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
