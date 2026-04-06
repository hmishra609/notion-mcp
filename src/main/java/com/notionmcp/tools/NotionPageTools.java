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
public class NotionPageTools {

    private static final Logger log = LoggerFactory.getLogger(NotionPageTools.class);

    private final NotionApiService notionApiService;

    public NotionPageTools(NotionApiService notionApiService) {
        this.notionApiService = notionApiService;
    }

    @Tool(description = "Search for pages and databases in the Notion workspace. Returns matching pages and databases with their IDs and titles.")
    public String searchNotion(
            @ToolParam(description = "The search query text to find pages or databases") String query) {
        try {
            JsonNode result = notionApiService.search(query);
            return formatSearchResults(result);
        } catch (Exception e) {
            log.error("Error searching Notion", e);
            return "Error searching Notion: " + e.getMessage();
        }
    }

    @Tool(description = "Create a new page in Notion. The page can be created under an existing page or inside a database. Optionally include markdown content for the page body.")
    public String createNotionPage(
            @ToolParam(description = "ID of the parent page or database where the new page will be created") String parentId,
            @ToolParam(description = "Type of the parent: 'page' for a regular page, 'database' for a database") String parentType,
            @ToolParam(description = "Title of the new page") String title,
            @ToolParam(description = "Optional page body content in markdown format. Supports headings (#, ##, ###), bullet lists (-), numbered lists (1.), to-do items (- [ ], - [x]), code blocks, quotes (>), and plain paragraphs. Pass empty string for no content.") String content) {
        try {
            List<JsonNode> children = null;
            if (content != null && !content.isBlank()) {
                children = MarkdownToNotionConverter.convert(content);
            }

            JsonNode result = notionApiService.createPage(parentId, parentType, title, children);

            String pageId = result.path("id").asText();
            String url = result.path("url").asText();
            return String.format("Page created successfully!\nID: %s\nURL: %s", pageId, url);
        } catch (Exception e) {
            log.error("Error creating Notion page", e);
            return "Error creating Notion page: " + e.getMessage();
        }
    }

    @Tool(description = "Get details of a Notion page by its ID, including its properties and metadata.")
    public String getNotionPage(
            @ToolParam(description = "The ID of the Notion page to retrieve") String pageId) {
        try {
            JsonNode result = notionApiService.getPage(pageId);
            String id = result.path("id").asText();
            String url = result.path("url").asText();
            String createdTime = result.path("created_time").asText();
            String lastEdited = result.path("last_edited_time").asText();

            // Try to extract title
            String title = extractTitle(result);

            return String.format("Page: %s\nID: %s\nURL: %s\nCreated: %s\nLast edited: %s",
                    title, id, url, createdTime, lastEdited);
        } catch (Exception e) {
            log.error("Error getting Notion page", e);
            return "Error getting Notion page: " + e.getMessage();
        }
    }

    @Tool(description = "Update the title of an existing Notion page.")
    public String updateNotionPageTitle(
            @ToolParam(description = "The ID of the page to update") String pageId,
            @ToolParam(description = "The new title for the page") String newTitle) {
        try {
            JsonNode result = notionApiService.updatePageTitle(pageId, newTitle);
            String url = result.path("url").asText();
            return String.format("Page title updated to '%s'\nURL: %s", newTitle, url);
        } catch (Exception e) {
            log.error("Error updating Notion page title", e);
            return "Error updating Notion page title: " + e.getMessage();
        }
    }

    private String formatSearchResults(JsonNode result) {
        JsonNode results = result.path("results");
        if (!results.isArray() || results.isEmpty()) {
            return "No results found.";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Found %d results:\n\n", results.size()));

        for (JsonNode item : results) {
            String type = item.path("object").asText();
            String id = item.path("id").asText();
            String url = item.path("url").asText();
            String title = extractTitle(item);

            sb.append(String.format("- [%s] %s\n  ID: %s\n  URL: %s\n\n",
                    type.toUpperCase(), title, id, url));
        }

        return sb.toString();
    }

    private String extractTitle(JsonNode item) {
        // Try properties.title (for pages)
        JsonNode properties = item.path("properties");
        if (properties.isObject()) {
            // Iterate all properties to find the title type
            var fields = properties.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                JsonNode prop = entry.getValue();
                if ("title".equals(prop.path("type").asText())) {
                    JsonNode titleArray = prop.path("title");
                    if (titleArray.isArray() && !titleArray.isEmpty()) {
                        return titleArray.get(0).path("plain_text").asText();
                    }
                }
            }
        }

        // Try title array directly (for databases)
        JsonNode titleArr = item.path("title");
        if (titleArr.isArray() && !titleArr.isEmpty()) {
            return titleArr.get(0).path("plain_text").asText();
        }

        return "(Untitled)";
    }
}
