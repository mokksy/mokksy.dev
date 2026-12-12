---
aliases:
  - /docs/ai-mocks/anthropic/
title: "Anthropic"
weight: 10
toc: true
summary: |-
  Mock the Anthropic Messages API, with SSE streaming and error simulation, for the official Anthropic SDK and LangChain4j.
---

Mock the [Anthropic Messages API](https://docs.anthropic.com/en/api). Set up a [client](../../mokksy/clients/) first.

## Configure the SDK

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import Anthropic from "@anthropic-ai/sdk";

const client = new Anthropic({
  apiKey: "test-key",
  baseURL: mokksy.baseUrl,
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
var client = AnthropicOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl(mokksy.baseUrl())
    .build();
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val client = AnthropicOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl(mokksy.baseUrl())
    .build()
```
{{< /tab >}}
{{< /code-tabs >}}

## Messages

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.anthropicMessages()
  .model("claude-sonnet-4-5")
  .userMessageContains("say 'Hello!'")
  .replyText("Hello!");

const message = await client.messages.create({
  model: "claude-sonnet-4-5",
  max_tokens: 100,
  messages: [{ role: "user", content: "Just say 'Hello!'" }],
});
const text = message.content.find((part) => part.type === "text");
console.log(text?.text); // Hello!
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.anthropic().messages()
    .model("claude-sonnet-4-5")
    .userMessageContains("say 'Hello!'")
    .replyText("Hello!");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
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
{{< /tab >}}
{{< /code-tabs >}}

Request matchers: `model`, `temperature`, `maxTokens`, `topP`, `topK`, `userId`, `userMessageContains`,
`systemMessageContains`.

## Streaming

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.anthropicMessages()
  .userMessageContains("count")
  .delayBetweenChunks(50)
  .replyStream(["One", ", two", ", three"]);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.anthropic().messages()
    .userMessageContains("count")
    .delayBetweenChunks(Duration.ofMillis(50))
    .replyStream(List.of("One", ", two", ", three"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.anthropic().messages().userMessageContains("count") respondsStream {
    chunks = listOf("One", ", two", ", three")
    delayBetweenChunks = 50.milliseconds
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Errors

```kotlin
mokksy.anthropic().messages().userMessageContains("boom") respondsError {
    status = 529
    body = """{"type":"error","error":{"type":"overloaded_error","message":"Overloaded"}}"""
}
```

## Integration with LangChain4j

```kotlin
mokksy.anthropic().messages().model("claude-sonnet-4-5").userMessageContains("LangChain4j") responds { text = "Hello" }

val model = AnthropicChatModel.builder()
    .apiKey("test-key")
    .baseUrl("${mokksy.baseUrl()}/v1")
    .modelName("claude-sonnet-4-5")
    .build()

println(model.chat("Hi from LangChain4j")) // Hello
```

## Raw stubs

| `respond.kind`              | Path           | Fields                              |
|-----------------------------|----------------|-------------------------------------|
| `anthropic.messages`        | `/v1/messages` | `text`, `stopReason`, `messageId`   |
| `anthropic.messages.stream` | `/v1/messages` | `chunks`, `stopReason`, `messageId` |
