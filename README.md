# Notion MCP Server

A Model Context Protocol (MCP) server that provides AI assistants with tools to interact with the Notion API. This server enables seamless integration between AI models and Notion workspaces, allowing for creation, reading, and manipulation of Notion pages and content.

## Features

- **Search Functionality**: Search for pages and databases in your Notion workspace
- **Page Management**: Create new pages, read page details, and update page titles
- **Content Manipulation**: Append markdown content to existing pages, automatically converting it to Notion blocks
- **Content Reading**: Extract and read the content of Notion pages
- **Markdown Support**: Full markdown-to-Notion conversion supporting:
  - Headings (H1, H2, H3)
  - Bullet lists
  - Numbered lists
  - To-do items (checked/unchecked)
  - Code blocks with syntax highlighting
  - Block quotes
  - Dividers
  - Plain text paragraphs

## Architecture

The server is built using:
- **Spring Boot 3.4.4** - Application framework
- **Spring AI 1.1.4** - MCP server implementation
- **Java 21** - Runtime environment
- **Jackson** - JSON processing
- **RestClient** - HTTP client for Notion API

### Key Components

- `NotionMcpApplication` - Main Spring Boot application
- `NotionApiService` - Service layer for Notion API interactions
- `NotionPageTools` - MCP tools for page operations
- `NotionBlockTools` - MCP tools for block/content operations
- `MarkdownToNotionConverter` - Utility for converting markdown to Notion block objects
- `NotionProperties` - Configuration properties for API settings

## Notion Setup

Before using this MCP server, you need to set up a Notion integration and grant it access to your workspace:

### 1. Create a Notion Integration

1. Go to [Notion Developers](https://developers.notion.com/)
2. Sign in with your Notion account
3. Click "New integration"
4. Give it a name (e.g., "Notion MCP Server")
5. Select the appropriate workspace
6. Choose capabilities (read, write, etc.) based on your needs
7. Copy the "Internal Integration Token" - this is your `NOTION_API_TOKEN`

### 2. Share Content with the Integration

For the integration to access your pages and databases:

1. Open the page or database in Notion
2. Click the "..." menu (Share)
3. Search for and select your integration
4. Grant appropriate permissions (read/write)

### 3. Get Page/Database IDs

To interact with specific pages or databases, you'll need their IDs:

- Page/Database URLs contain the ID: `https://www.notion.so/workspace/PAGE_ID?title=...`
- The ID is the long string after the title parameter
- Alternatively, use the search tool to find and extract IDs programmatically

## Configuration

The server requires the following environment variable:

```bash
export NOTION_API_TOKEN=your_notion_api_token_here
```

Additional configuration can be found in `src/main/resources/application.yml`:

- Server runs on port 8080
- Uses Notion API v2022-06-28
- Debug logging enabled for the application and MCP components

## Building and Running

### Prerequisites

- Java 21 or higher
- Maven 3.6+
- A valid Notion API token with appropriate permissions

### Build

```bash
mvn clean package
```

### Run

```bash
# Set your Notion API token
export NOTION_API_TOKEN=your_token_here

# Run the application
java -jar target/notion-mcp-server-1.0.0-SNAPSHOT.jar
```

The server will start on `http://localhost:8080` and expose the MCP endpoint at `/mcp`.

## MCP Tools

The server provides the following MCP tools:

### Page Tools
- `searchNotion` - Search for pages and databases
- `createNotionPage` - Create a new page with optional markdown content
- `getNotionPage` - Get details of a specific page
- `updateNotionPageTitle` - Update the title of an existing page

### Block Tools
- `appendBlocksToPage` - Append markdown content to a page
- `readPageContent` - Read all content blocks from a page

## Example Usage

See `mcp_client.mjs` for a sample client that demonstrates:
1. Searching for pages
2. Extracting page IDs from search results
3. Reading page content

## Security

- API tokens are read from environment variables, not hardcoded
- No sensitive data is logged or exposed in responses
- All API calls include proper authentication headers

## Development

The project follows standard Spring Boot conventions:
- Configuration in `application.yml`
- Dependency injection for services and tools
- Comprehensive logging with SLF4J
- Unit tests can be added using Spring Boot Test starter

## License

This project is provided as-is for educational and integration purposes.
