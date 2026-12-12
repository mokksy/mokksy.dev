---
title: "OpenAI Java SDK"
weight: 50
toc: true
description: Test code that uses the official OpenAI Java SDK against a local Mokksy server.
summary: |-
  Test code that uses the official OpenAI Java SDK against a local Mokksy server.
---

Use Mokksy's [OpenAI mock](../../ai/openai/) when production code calls the official
[openai-java](https://github.com/openai/openai-java). Your test runs the real SDK client against a local Mokksy server by replacing only the base
URL and using a dummy credential.

```text
Integration test -> openai-java client -> Mokksy
```

Set up a [Mokksy client](../../mokksy/clients/) first; `mokksy` below is a started `MokksyServer`.

## Configure the client

```kotlin
val client = OpenAIOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl("${mokksy.baseUrl()}/v1")
    .build()
```

## Test a request

```kotlin
mokksy.openai().chat()
    .model("gpt-4o-mini")
    .userMessageContains("say 'Hello!'") responds {
    text = "Hello!"
    finishReason = "stop"
}

val result = client.chat().completions().create(
    ChatCompletionCreateParams.builder()
        .model("gpt-4o-mini")
        .addUserMessage("Just say 'Hello!'")
        .build(),
)
println(result.choices().first().message().content().get()) // Hello!
```

## Next steps

- [OpenAI provider reference](../../ai/openai/) for streaming, errors, Responses, embeddings, and moderation
- [LangChain4j](../langchain4j/) if the SDK is hidden behind LangChain4j
- [Spring Boot](../spring-boot/) or [Quarkus](../quarkus/) for application-level base URL configuration
- [Integrations overview](../) for all client and framework guides
