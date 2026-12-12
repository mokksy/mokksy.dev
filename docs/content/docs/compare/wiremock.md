---
title: "Mokksy vs WireMock"
weight: 10
toc: true
description: Compare Mokksy and WireMock for HTTP integration testing, SSE, chunked streaming, deterministic failures, and cross-language integration tests.
summary: |-
  Compare Mokksy and WireMock for integration testing, especially SSE, streaming APIs, and failure simulation.
aliases:
  - /docs/mokksy/wiremock-alternative/
---

Mokksy and WireMock both stub HTTP requests and verify what clients send. They use different controls for response timing and connection failures.

| Capability | Mokksy | WireMock |
|------------|--------|----------|
| Chunked responses | Write a script with individual chunks and delays | [Chunked Dribble Delay](https://wiremock.org/docs/simulating-faults/#chunked-dribble-delay) splits a fixed response body over a total duration |
| Connection faults | Abort a scripted stream at a chosen step | [Fault responses](https://wiremock.org/docs/simulating-faults/#bad-responses) include malformed response chunks and connection resets |
| Request verification | Inspect the journal and check for unmatched requests or unused stubs | [Verify requests](https://wiremock.org/docs/verifying/) against matching criteria |

Mokksy also supports [live streams and SSE scripts](../../mokksy/server/#scripted-streams) and
[provider and protocol stubs](../../ai/) for OpenAI, Anthropic, Gemini, Ollama, MCP, and A2A.
