package com.notionmcp.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts simple markdown text into Notion block objects.
 *
 * Supported syntax:
 * - # Heading 1, ## Heading 2, ### Heading 3
 * - - Bullet item
 * - 1. Numbered item
 * - - [ ] / - [x] To-do items
 * - > Quote
 * - --- Divider
 * - ```lang ... ``` Code blocks
 * - Plain text → paragraph
 */
public class MarkdownToNotionConverter {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<JsonNode> convert(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            return List.of();
        }

        List<JsonNode> blocks = new ArrayList<>();
        String[] lines = markdown.split("\n");
        int i = 0;

        while (i < lines.length) {
            String line = lines[i];

            // Code block
            if (line.startsWith("```")) {
                String language = line.substring(3).trim();
                if (language.isEmpty()) language = "plain text";
                StringBuilder code = new StringBuilder();
                i++;
                while (i < lines.length && !lines[i].startsWith("```")) {
                    if (code.length() > 0) code.append("\n");
                    code.append(lines[i]);
                    i++;
                }
                blocks.add(createCodeBlock(code.toString(), language));
                i++; // skip closing ```
                continue;
            }

            // Divider
            if (line.trim().equals("---") || line.trim().equals("***")) {
                blocks.add(createDivider());
                i++;
                continue;
            }

            // Heading 3
            if (line.startsWith("### ")) {
                blocks.add(createHeading(line.substring(4).trim(), 3));
                i++;
                continue;
            }

            // Heading 2
            if (line.startsWith("## ")) {
                blocks.add(createHeading(line.substring(3).trim(), 2));
                i++;
                continue;
            }

            // Heading 1
            if (line.startsWith("# ")) {
                blocks.add(createHeading(line.substring(2).trim(), 1));
                i++;
                continue;
            }

            // To-do (checked)
            if (line.startsWith("- [x] ") || line.startsWith("- [X] ")) {
                blocks.add(createTodo(line.substring(6).trim(), true));
                i++;
                continue;
            }

            // To-do (unchecked)
            if (line.startsWith("- [ ] ")) {
                blocks.add(createTodo(line.substring(6).trim(), false));
                i++;
                continue;
            }

            // Bullet list
            if (line.startsWith("- ") || line.startsWith("* ")) {
                blocks.add(createBulletedListItem(line.substring(2).trim()));
                i++;
                continue;
            }

            // Numbered list
            if (line.matches("^\\d+\\.\\s.*")) {
                String content = line.replaceFirst("^\\d+\\.\\s", "");
                blocks.add(createNumberedListItem(content.trim()));
                i++;
                continue;
            }

            // Quote
            if (line.startsWith("> ")) {
                blocks.add(createQuote(line.substring(2).trim()));
                i++;
                continue;
            }

            // Empty line - skip
            if (line.trim().isEmpty()) {
                i++;
                continue;
            }

            // Default: paragraph
            blocks.add(createParagraph(line.trim()));
            i++;
        }

        return blocks;
    }

    private static JsonNode createParagraph(String text) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "paragraph");
        ObjectNode paragraph = mapper.createObjectNode();
        paragraph.set("rich_text", createRichText(text));
        block.set("paragraph", paragraph);
        return block;
    }

    private static JsonNode createHeading(String text, int level) {
        String type = "heading_" + level;
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", type);
        ObjectNode heading = mapper.createObjectNode();
        heading.set("rich_text", createRichText(text));
        block.set(type, heading);
        return block;
    }

    private static JsonNode createBulletedListItem(String text) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "bulleted_list_item");
        ObjectNode item = mapper.createObjectNode();
        item.set("rich_text", createRichText(text));
        block.set("bulleted_list_item", item);
        return block;
    }

    private static JsonNode createNumberedListItem(String text) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "numbered_list_item");
        ObjectNode item = mapper.createObjectNode();
        item.set("rich_text", createRichText(text));
        block.set("numbered_list_item", item);
        return block;
    }

    private static JsonNode createTodo(String text, boolean checked) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "to_do");
        ObjectNode todo = mapper.createObjectNode();
        todo.set("rich_text", createRichText(text));
        todo.put("checked", checked);
        block.set("to_do", todo);
        return block;
    }

    private static JsonNode createQuote(String text) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "quote");
        ObjectNode quote = mapper.createObjectNode();
        quote.set("rich_text", createRichText(text));
        block.set("quote", quote);
        return block;
    }

    private static JsonNode createCodeBlock(String code, String language) {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "code");
        ObjectNode codeNode = mapper.createObjectNode();
        codeNode.set("rich_text", createRichText(code));
        codeNode.put("language", language);
        block.set("code", codeNode);
        return block;
    }

    private static JsonNode createDivider() {
        ObjectNode block = mapper.createObjectNode();
        block.put("object", "block");
        block.put("type", "divider");
        block.set("divider", mapper.createObjectNode());
        return block;
    }

    private static ArrayNode createRichText(String text) {
        ArrayNode richText = mapper.createArrayNode();
        ObjectNode textObj = mapper.createObjectNode();
        textObj.put("type", "text");
        ObjectNode textContent = mapper.createObjectNode();
        textContent.put("content", text);
        textObj.set("text", textContent);
        richText.add(textObj);
        return richText;
    }
}
