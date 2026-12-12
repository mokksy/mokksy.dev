---
title: "LangChain4j"
weight: 30
toc: true
description: Use Mokksy with LangChain4j to test provider-backed chat and streaming flows without real OpenAI, Anthropic, or Ollama calls.
summary: |-
  LangChain4j integrations for Mokksy across OpenAI, Anthropic, and Ollama-backed tests.
---

Use Mokksy's AI API mocks when your LangChain4j code talks to a provider API. They add
provider-compatible request and response shapes to HTTP and SSE mocking.

## Supported provider guides

This is a routing guide for LangChain4j. Choose the provider page that matches the model client configured in your application.

- [OpenAI with LangChain4j](../../ai/openai/#integration-with-langchain4j)
- [Anthropic with LangChain4j](../../ai/anthropic/#integration-with-langchain4j)
- [Ollama with LangChain4j](../../ai/ollama/#integration-with-langchain4j)

## Product choice

- Use [Mokksy](../../mokksy/) directly for generic HTTP dependencies.
- Use the [AI API mocks](../../ai/) for provider-backed LangChain4j tests.
