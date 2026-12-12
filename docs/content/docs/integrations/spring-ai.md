---
title: "Spring AI"
weight: 40
toc: true
description: Test Spring AI clients against provider-compatible Mokksy endpoints for deterministic OpenAI behavior, including streaming.
summary: |-
  Spring AI integration guide for Mokksy's OpenAI mock.
---

Spring AI sits on top of provider APIs, so use Mokksy's AI API mocks rather than raw HTTP
stubs. Use the provider-specific guide that matches your Spring AI client.

## Supported provider guides

This is a routing guide for Spring AI. Choose the provider page that matches the Spring AI client configured in your application.

- [OpenAI with Spring AI](../../ai/openai/#integration-with-spring-ai)

These guides cover provider-compatible request formats, streaming behavior, and error handling
without live provider credentials, rate limits, or provider outages.

## Product choice

- Use [Mokksy](../../mokksy/) for general HTTP services in Spring applications.
- Use the [AI API mocks](../../ai/) for Spring AI clients.
