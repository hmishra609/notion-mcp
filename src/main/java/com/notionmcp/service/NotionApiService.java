package com.notionmcp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class NotionApiService {

    private static final Logger log = LoggerFactory.getLogger(NotionApiService.class);

    private final RestClient notionRestClient;
    private final ObjectMapper objectMapper;

    public NotionApiService(RestClient notionRestClient, ObjectMapper objectMapper) {
        this.notionRestClient = notionRestClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Search for pages and databases in the workspace.
     */
    public JsonNode search(String query) {
        log.debug("Searching Notion for: {}", query);

        ObjectNode body = objectMapper.createObjectNode();
        body.put("query", query);
        body.put("page_size", 10);

        return notionRestClient.post()
                .uri("/search")
                .body(body)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Get a page by ID.
     */
    public JsonNode getPage(String pageId) {
        log.debug("Getting page: {}", pageId);

        return notionRestClient.get()
                .uri("/pages/{pageId}", pageId)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Create a new page.
     *
     * @param parentId   The ID of the parent page or database
     * @param parentType "page" or "database"
     * @param title      The title of the new page
     * @param children   Optional list of block objects for the page body
     */
    public JsonNode createPage(String parentId, String parentType, String title, List<JsonNode> children) {
        log.debug("Creating page '{}' under {} {}", title, parentType, parentId);

        ObjectNode body = objectMapper.createObjectNode();

        // Set parent
        ObjectNode parent = objectMapper.createObjectNode();
        if ("database".equalsIgnoreCase(parentType)) {
            parent.put("database_id", parentId);
        } else {
            parent.put("page_id", parentId);
        }
        body.set("parent", parent);

        // Set title property
        ObjectNode properties = objectMapper.createObjectNode();
        ObjectNode titleProp = objectMapper.createObjectNode();
        ArrayNode titleArray = objectMapper.createArrayNode();
        ObjectNode textObj = objectMapper.createObjectNode();
        ObjectNode textContent = objectMapper.createObjectNode();
        textContent.put("content", title);
        textObj.set("text", textContent);
        textObj.put("type", "text");
        titleArray.add(textObj);
        titleProp.set("title", titleArray);
        properties.set("title", titleProp);
        body.set("properties", properties);

        // Set children blocks if provided
        if (children != null && !children.isEmpty()) {
            ArrayNode childrenArray = objectMapper.createArrayNode();
            children.forEach(childrenArray::add);
            body.set("children", childrenArray);
        }

        return notionRestClient.post()
                .uri("/pages")
                .body(body)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Update a page's properties (e.g., title).
     */
    public JsonNode updatePageTitle(String pageId, String newTitle) {
        log.debug("Updating page {} title to '{}'", pageId, newTitle);

        ObjectNode body = objectMapper.createObjectNode();
        ObjectNode properties = objectMapper.createObjectNode();
        ObjectNode titleProp = objectMapper.createObjectNode();
        ArrayNode titleArray = objectMapper.createArrayNode();
        ObjectNode textObj = objectMapper.createObjectNode();
        ObjectNode textContent = objectMapper.createObjectNode();
        textContent.put("content", newTitle);
        textObj.set("text", textContent);
        textObj.put("type", "text");
        titleArray.add(textObj);
        titleProp.set("title", titleArray);
        properties.set("title", titleProp);
        body.set("properties", properties);

        return notionRestClient.patch()
                .uri("/pages/{pageId}", pageId)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Append block children to a page or block.
     */
    public JsonNode appendBlocks(String blockId, List<JsonNode> children) {
        log.debug("Appending {} blocks to {}", children.size(), blockId);

        ObjectNode body = objectMapper.createObjectNode();
        ArrayNode childrenArray = objectMapper.createArrayNode();
        children.forEach(childrenArray::add);
        body.set("children", childrenArray);

        return notionRestClient.patch()
                .uri("/blocks/{blockId}/children", blockId)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
    }

    /**
     * Get block children (page content).
     */
    public JsonNode getBlockChildren(String blockId) {
        log.debug("Getting block children for: {}", blockId);

        return notionRestClient.get()
                .uri("/blocks/{blockId}/children", blockId)
                .retrieve()
                .body(JsonNode.class);
    }
}
