# JUG Vienna Raffle MCP Server Setup

This document explains how to set up and use the MCP (Model Context Protocol) server to expose admin functionality to AI assistants like Claude.

## What is MCP?

MCP (Model Context Protocol) is an open protocol that standardizes how applications provide context to Large Language Models. It enables Claude and other AI assistants to interact with your application's data and functionality through a unified interface.

## Prerequisites

1. Spring Boot 3.x application (✓ already using 3.4.4)
2. Java 17+ (✓ already configured)
3. OAuth 2.0 provider for authentication (optional but recommended)

## Setup Steps

### 1. Add MCP Dependencies

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mcp-server-webmvc-spring-boot-starter</artifactId>
    <version>1.0.0-M6</version>
</dependency>
```

### 2. Enable MCP Profile

Run the application with the MCP profile enabled:

```bash
mvn spring-boot:run -Dspring.profiles.active=mcp
```

Or for production:

```bash
java -jar target/jug-vienna-raffle-1.0-SNAPSHOT.jar --spring.profiles.active=production,mcp
```

### 3. Configure Authentication (Optional but Recommended)

Set up OAuth 2.0 environment variables:

```bash
export MCP_OAUTH_ISSUER_URI="https://your-auth-provider.com"
export MCP_OAUTH_AUDIENCE="jug-vienna-raffle-mcp"
```

### 4. Test the MCP Server

Once running, the MCP server will be available at:

```
http://localhost:8080/mcp
```

## Available MCP Tools

The following tools are exposed through the MCP server:

### Event Management
- `getAllEvents` - Get all events in the system
- `getEventDraft` - Get details of a specific event draft
- `saveEventDraft` - Create or update an event draft
- `generateEventDescription` - Generate event description from talks and speakers

### Talk Management
- `getEventTalks` - Get all talks for an event
- `createTalk` - Create a new talk for an event
- `updateTalk` - Update an existing talk
- `deleteTalk` - Delete a talk

### Speaker Management
- `getAllSpeakers` - Get all speakers with optional search
- `getActiveSpeakers` - Get all active speakers
- `getSpeaker` - Get speaker by ID
- `createSpeaker` - Create a new speaker
- `updateSpeaker` - Update an existing speaker

### Company Management
- `getAllCompaniesWithSpeakers` - Get all companies with their associated speakers
- `getAllCompanies` - Get all companies
- `getCompany` - Get company by ID

### Prize Management
- `getEventPrizes` - Get all prizes for an event
- `createPrize` - Create a new prize for an event
- `updatePrize` - Update an existing prize
- `deletePrize` - Delete a prize

## Using with Claude Code

To use the MCP server with Claude Code:

1. Start your Spring Boot application with the MCP profile
2. In Claude Code, configure the remote MCP server:
   ```
   Server URL: http://localhost:8080/mcp
   Authentication: Bearer <your-oauth-token>
   ```
3. Claude will now be able to interact with your admin functionality

## Example Claude Interactions

Once connected, you can ask Claude to:

- "Show me all upcoming events"
- "Create a new talk for event ID 123 about Spring Boot"
- "List all active speakers who work at Oracle"
- "Update the description for the Java 21 talk"
- "Add a new prize from IntelliJ for the next event"

## Security Considerations

1. **Authentication**: Always use OAuth 2.0 in production
2. **Authorization**: Consider implementing role-based access control
3. **Rate Limiting**: Configured to prevent abuse (60 req/min, 1000 req/hr)
4. **CORS**: Only allow trusted origins
5. **HTTPS**: Use HTTPS in production

## Troubleshooting

### Enable Debug Logging

Add to `application.yml`:

```yaml
logging:
  level:
    org.springframework.ai.mcp: DEBUG
```

### Common Issues

1. **401 Unauthorized**: Check OAuth token and configuration
2. **404 Not Found**: Ensure MCP profile is active
3. **500 Server Error**: Check application logs for use case errors

## Extending the MCP Server

To add new tools:

1. Add the use case dependency to `AdminMcpTools`
2. Create a new method annotated with `@McpTool`
3. Provide a clear description for AI understanding
4. Return structured data (records, lists, maps)

Example:

```java
@McpTool(description = "Search for talks by keyword")
public List<TalkRecord> searchTalks(String keyword) {
    return searchTalksUseCase.execute(keyword);
}
```

## References

- [Spring AI MCP Documentation](https://docs.spring.io/spring-ai/reference/api/mcp.html)
- [MCP Protocol Specification](https://modelcontextprotocol.io/docs)
- [Claude Code MCP Integration](https://docs.anthropic.com/claude-code/mcp)