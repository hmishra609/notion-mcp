import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { SSEClientTransport } from "@modelcontextprotocol/sdk/client/sse.js";

const transport = new SSEClientTransport(new URL("http://127.0.0.1:8080/mcp"));
const client = new Client({ name: "notion-cli", version: "1.0.0" });

await client.connect(transport);

// Step 1: Search for the page
console.log("=== Searching for 'Web Security' ===");
const searchResult = await client.callTool({ name: "searchPages", arguments: { query: "Web Security" } });
console.log(JSON.stringify(searchResult, null, 2));

// Try to extract page ID from the search result
const resultText = searchResult.content?.[0]?.text || JSON.stringify(searchResult);
console.log("\n=== Search Result Text ===");
console.log(resultText);

// Extract page ID using regex (Notion IDs are 32 hex chars or UUID format)
const idMatch = resultText.match(/[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}/i) 
             || resultText.match(/[a-f0-9]{32}/i);

if (idMatch) {
  const pageId = idMatch[0];
  console.log(`\n=== Reading page content (ID: ${pageId}) ===`);
  const pageContent = await client.callTool({ name: "readPageContent", arguments: { pageId } });
  console.log(JSON.stringify(pageContent, null, 2));
} else {
  console.log("\nCould not extract page ID from search results.");
}

await client.close();
