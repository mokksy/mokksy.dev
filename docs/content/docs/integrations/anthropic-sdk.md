---
title: "Anthropic Java SDK"
weight: 60
toc: true
description: Test code that uses the official Anthropic Java SDK against a local Mokksy server.
summary: |-
  Test code that uses the official Anthropic Java SDK against a local Mokksy server.
---

Use Mokksy's [Anthropic mock](../../ai/anthropic/) when production code calls the official
[anthropic-java](https://github.com/anthropics/anthropic-sdk-java). Your test runs the real SDK client against a local Mokksy server by replacing only the base
URL and using a dummy credential.

```text
Integration test -> anthropic-java client -> Mokksy
```

Set up a [Mokksy client](../../mokksy/clients/) first; `mokksy` below is a started `MokksyServer`.

## Configure the client

```kotlin
val client = AnthropicOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl(mokksy.baseUrl())
    .build()
```

## Test a request

```kotlin
mokksy.anthropic().messages()
    .model("claude-sonnet-4-5")
    .userMessageContains("say 'Hello!'") responds {
    text = "Hello!"
    finishReason = "end_turn"
}

val message = client.messages().create(
    MessageCreateParams.builder()
        .model("claude-sonnet-4-5")
        .maxTokens(100)
        .addUserMessage("Just say 'Hello!'")
        .build(),
)
println(message.content().first().text().get().text()) // Hello!
```

## Next steps

- [Anthropic provider reference](../../ai/anthropic/) for streaming and error responses
- [LangChain4j](../langchain4j/) if the SDK is hidden behind LangChain4j
- [Spring Boot](../spring-boot/) or [Quarkus](../quarkus/) for application-level base URL configuration
- [Integrations overview](../) for all client and framework guides
