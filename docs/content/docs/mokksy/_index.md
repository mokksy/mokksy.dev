---
title: Mokksy
weight: 10
description: Mock HTTP APIs with real-world behavior in any language.
summary: |-
  Mokksy is a Rust-powered mock server for HTTP and SSE integration tests. Test streaming, retries, timeouts, and deterministic failures in any language.
---
[![GitHub stars](https://img.shields.io/github/stars/mokksy/mokksy?style=social)](https://github.com/mokksy/mokksy)

## Why Mokksy?

Mokksy replaces external HTTP dependencies in integration tests. Point your application or SDK client at a local Mokksy server, define the responses you expect, and run the test without calling external services.

It is especially useful when static JSON responses are not enough: streaming APIs, Server-Sent Events (SSE), delayed chunks, retry scenarios, file uploads, and failure paths.

## Key Features

- **Streaming Support**: true support for streaming responses and [Server-Side Events (SSE)][sse]
- **Response Control**: define HTTP status, headers, body content, stream chunks, and delays in test code
- **Delay Simulation**: simulate response delays and delays between individual chunks
- **Failure Simulation**: model rate limits, retry-after responses, malformed payloads, hanging streams, and timeout paths
- **Specificity-Based Matching**: When multiple stubs match a request, Mokksy automatically selects the most specific
  one — no explicit priority configuration required for common cases
- **AI and agent APIs**: mock OpenAI, Anthropic, Gemini, and Ollama APIs, [MCP tools, prompts, and resources](../ai/mcp/), and A2A agents

## Product architecture

```text
Application under test -> Mokksy -> Stubbed external HTTP API
```

```text
Client opens SSE connection -> Mokksy sends event chunks -> Client handles completion, delay, or timeout
```

```text
Provider stub builders -> Mokksy HTTP/SSE server -> OpenAI/Anthropic/Gemini-compatible responses
```

The [standalone Rust server](./server/) handles matching, streaming, and the request journal. Configure it through [client libraries or plain HTTP](./clients/), or load stubs from YAML.

## Quick start

Start with [Quick Start (5 minutes)](./quick-start/) if you want the shortest path from an empty test to a running local mock server.
Then use [First integration test](./first-integration-test/) to wire Mokksy into application code and verify the request journal.

## Reference

- [Standalone Rust server](./server/) for installation and configuration
- [Stub format and matching](./server/#stub-format)
- [Scripted streams and connection drops](./server/#scripted-streams)
- [Server clients and request verification](./clients/)
- [Integrations](../integrations/) for applications and SDKs
- [WireMock comparison](../compare/wiremock/)

[sse]: https://html.spec.whatwg.org/multipage/server-sent-events.html "Server-Side Events Specification"
