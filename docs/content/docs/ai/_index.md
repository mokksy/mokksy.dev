---
aliases:
  - /docs/ai-mocks/
title: "AI APIs"
weight: 20
summary: |-
  Mock OpenAI, Anthropic, Gemini, Ollama, MCP, and A2A APIs with Mokksy, from TypeScript, Java, Kotlin, Rust, or any language over HTTP.
---

Mokksy mocks AI provider APIs, MCP endpoints, and A2A agents for tests and local development. Your test drives
[`mokksy`](../mokksy/server/), a standalone Rust binary: the real provider SDK calls the mock endpoint, and a
thin [client](../mokksy/clients/) registers stubs through the admin API. Matching, SSE and NDJSON streaming, delays, and
the request journal all live in the server.

```mermaid
flowchart LR
    T[Test code] -- "register stubs (/__mokksy/*)" --> S[Mokksy]
    A["Your app + SDK"] -- provider API calls --> S
```

The server clients are `dev.mokksy.client.kt.MokksyServer` (Kotlin) and `dev.mokksy.client.MokksyServer` (Java).
In TypeScript, use `MokksyClient` from `@mokksy/mokksy`. Python tests can register stubs through the [HTTP admin API](../mokksy/server/#admin-api).

## Providers and protocols

- [OpenAI](./openai/)
- [Anthropic](./anthropic/)
- [Gemini](./gemini/)
- [Ollama](./ollama/)
- [Model Context Protocol (MCP)](./mcp/)
- [Agent-to-Agent Protocol (A2A)](./a2a/)

## Feature support matrix

| Feature          | OpenAI    | Anthropic | Gemini | Ollama   | MCP | A2A |
|------------------|-----------|-----------|--------|----------|-----|-----|
| Request/response | ✅         | ✅         | ✅      | ✅        | ✅   | ✅   |
| Streaming        | ✅         | ✅         | ✅      | ✅        | Single SSE reply | ✅   |
| Embeddings       | ✅         | -         | ❌      | ✅        | -   | -   |
| Moderation       | ✅         | -         | -      | -        | -   | -   |
| Additional APIs  | Responses | -         | -      | Generate | Tools, resources, prompts | -   |

Any other HTTP or SSE API can be mocked with the generic `raw`, `sse`, and `stream` replies, see
[Standalone server](../mokksy/server/#reply-kinds).
