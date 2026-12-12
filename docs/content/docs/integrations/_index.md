---
title: "Integrations"
weight: 30
toc: true
description: Use Mokksy with Spring Boot, Quarkus, LangChain4j, Spring AI, the OpenAI SDK, and the Anthropic SDK.
summary: |-
  Shared integration guides for Mokksy across backend frameworks, AI frameworks such as LangChain4j and Spring AI, and provider SDKs.
aliases:
  - /docs/mokksy/ecosystem-integrations/
---

Use this section when your application, framework, or SDK can be pointed at a configurable base
URL. These pages are organized by the client or framework you use. For general HTTP dependencies,
use Mokksy directly. For AI provider SDKs and frameworks such as LangChain4j or Spring AI,
use Mokksy's provider-specific AI mocks.

If you need the supported endpoint surface or mock DSL for one provider rather than client setup,
start from the [AI provider reference](../ai/).

## Backend frameworks

- [Spring Boot](./spring-boot/) for `RestClient`, `WebClient`, and property-driven HTTP clients
- [Quarkus](./quarkus/) for tests that replace outbound HTTP or AI provider dependencies

## AI frameworks and SDKs

- [LangChain4j](./langchain4j/) for provider-backed LangChain4j tests
- [Spring AI](./spring-ai/) for Spring AI clients that need deterministic provider behavior
- [OpenAI SDK](./openai-sdk/) for the official `openai-java` client
- [Anthropic SDK](./anthropic-sdk/) for the official Anthropic Java client

## Which product should you use?

- Use [Mokksy](../mokksy/) when the dependency is a general HTTP API, SSE endpoint, or internal service.
- Use the [AI API mocks](../ai/) when the dependency is OpenAI, Anthropic, Gemini, Ollama, or A2A.

## Provider references

- [OpenAI](../ai/openai/)
- [Anthropic](../ai/anthropic/)
- [Gemini](../ai/gemini/)
- [Ollama](../ai/ollama/)
- [Model Context Protocol (MCP)](../ai/mcp/)
- [Agent-to-Agent Protocol (A2A)](../ai/a2a/)
