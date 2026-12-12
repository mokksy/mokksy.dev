---
title: "Mokksy"
weight: 1
summary: |-
  Documentation for Mokksy. Mock HTTP, streaming, and AI provider APIs in integration tests.
---

Mokksy is a fast, standalone Rust server that replaces external HTTP services in integration tests. Register stubs, match requests, stream SSE responses, and reproduce failures from any language.

It can also mock OpenAI, Anthropic, Gemini, and Ollama responses, plus [MCP servers](./ai/mcp/) over Streamable HTTP and A2A agents.

## Start here

- [Quick Start (5 minutes)](./mokksy/quick-start/)
- [First integration test](./mokksy/first-integration-test/)
- [Scripted and live streams](./mokksy/server/#scripted-streams)

## Overview

- [Mokksy](./mokksy/)
- [AI APIs](./ai/)

## Server reference

- [Standalone server](./mokksy/server/) for installation, YAML, and the admin API
- [Stub format and request matching](./mokksy/server/#stub-format)
- [Server clients](./mokksy/clients/) for TypeScript, Java, Kotlin, and Rust, with an HTTP example for Python

## Shared integrations

- [Integrations overview](./integrations/)
- [Spring Boot](./integrations/spring-boot/)
- [Quarkus](./integrations/quarkus/)
- [LangChain4j](./integrations/langchain4j/)
- [Spring AI](./integrations/spring-ai/)
- [OpenAI SDK](./integrations/openai-sdk/)
- [Anthropic SDK](./integrations/anthropic-sdk/)

## Compare and migrate

- [Mokksy vs WireMock](./compare/wiremock/)

## AI APIs

- [OpenAI](./ai/openai/)
- [Anthropic](./ai/anthropic/)
- [Gemini](./ai/gemini/)
- [Ollama](./ai/ollama/)
- [Model Context Protocol (MCP)](./ai/mcp/)
- [Agent-to-Agent Protocol (A2A)](./ai/a2a/)

## API Reference

- [HTTP admin API](./mokksy/server/#admin-api)
