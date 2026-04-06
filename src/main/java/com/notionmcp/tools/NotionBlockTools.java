package com.notionmcp.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.notionmcp.service.NotionApiService;
import com.notionmcp.util.MarkdownToNotionConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotionBlockTools {

    private static final Logger log = LoggerFactory.getLogger(NotionBlockTools.class);

    private final NotionApiService notionApiService;

    public NotionBlockTools(NotionApiService notionApiService) {
        this.notionApiService = notionApiService;
    }

    @Tool(description = "Append content blocks to an existing Notion page. Content is provided in markdown format and automatically converted to Notion blocks. Supports headings, bullet lists, numbered lists, to-do items, code blocks, quotes, dividers, and paragraphs.")
    public String appendBlocksToPage(
            @ToolParam(description = "ID of the page or block to append content to") String blockId,
            @ToolParam(description = "Content in markdown format to append. Supports: # heading1, ## heading2, ### heading3, - bullet, 1. numbered, - [ ] todo, - [x] done, ```code```, > quote, --- divider, and plain text paragraphs.") String markdownContent) {
        try {
            List<JsonNode> blocks = MarkdownToNotionConverter.convert(markdownContent);
            if (blocks.isEmpty()) {
                return "No content to append (empty or invalid markdown).";
            }

            JsonNode result = notionApiService.appendBlocks(blockId, blocks);
            JsonNode results = result.path("results");
            int count = results.isArray() ? results.size() : 0;

            return String.format("Successfully appended %d block(s) to the page.", count);
        } catch (Exception e) {
            log.error("Error appending blocks to Notion", e);
            return "Error appending blocks: " + e.getMessage();
        }
    }

    @Tool(description = "Read all content blocks from a Notion page. Returns the text content of each block.")
    public String readPageContent(
            @ToolParam(description = "ID of the page to read content from") String pageId) {
        try {
            JsonNode result = notionApiService.getBlockChildren(pageId);
            JsonNode results = result.path("results");

            if (!results.isArray() || results.isEmpty()) {
                return "The page has no content blocks.";
            }

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Page has %d block(s):\n\n", results.size()));

            for (JsonNode block : results) {
                String type = block.path("type").asText();
                String blockId = block.path("id").asText();
                String text = extractBlockText(block, type);

                sb.append(String.format("[%s] (id: %s) %s\n", type, blockId, text));
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("Error reading page content", e);
            return "Error reading page content: " + e.getMessage();
        }
    }

    private String extractBlockText(JsonNode block, String type) {
        // Most block types have a rich_text array
        JsonNode richText = block.path(type).path("rich_text");
        if (richText.isArray()) {
            StringBuilder text = new StringBuilder();
            for (JsonNode rt : richText) {
                text.append(rt.path("plain_text").asText());
            }
            return text.toString();
        }

        // Special cases
        if ("divider".equals(type)) {
            return "---";
        }

        return "(non-text block)";
    }
}
