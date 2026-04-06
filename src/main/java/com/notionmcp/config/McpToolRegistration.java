package com.notionmcp.config;

import com.notionmcp.tools.NotionBlockTools;
import com.notionmcp.tools.NotionPageTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolRegistration {

    @Bean
    public ToolCallbackProvider notionToolCallbackProvider(
            NotionPageTools pageTools,
            NotionBlockTools blockTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(pageTools, blockTools)
                .build();
    }
}
