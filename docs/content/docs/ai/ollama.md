---
aliases:
  - /docs/ai-mocks/ollama/
title: "Ollama"
weight: 40
toc: true
summary: |-
  Mock the Ollama chat, generate, and embed endpoints, with NDJSON streaming, for LangChain4j, Spring AI, or any HTTP client.
---

Mock the [Ollama API](https://github.com/ollama/ollama/blob/main/docs/api.md). Set up a [client](../../mokksy/clients/) first
and point your Ollama client at the mock server’s base URL.

## Chat

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.ollamaChat()
  .model("llama3")
  .userMessageContains("say hello")
  .replyText("Hello!");
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.ollama().chat().model("llama3").userMessageContains("say hello").replyText("Hello!");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.ollama().chat().model("llama3").userMessageContains("say hello") responds {
    text = "Hello!"
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Generate

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.ollamaGenerate().model("llama3").promptContains("sky").replyText("Blue");
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.ollama().generate().model("llama3").promptContains("sky").replyText("Blue");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.ollama().generate().model("llama3").promptContains("sky") responds {
    text = "Blue"
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Streaming

Ollama streams NDJSON. Add an explicit matcher for `stream: true` to limit the stub to requests that send it.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.ollamaChat()
  .matchEquals("/stream", true)
  .userMessageContains("count")
  .delayBetweenChunks(50)
  .replyStream(["One", ", two", ", three"]);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.ollama().chat()
    .stream(true)
    .userMessageContains("count")
    .delayBetweenChunks(Duration.ofMillis(50))
    .replyStream(List.of("One", ", two", ", three"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.ollama().chat().stream(true).userMessageContains("count") respondsStream {
    chunks = listOf("One", ", two", ", three")
    delayBetweenChunks = 50.milliseconds
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Embeddings

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.ollamaEmbed().model("all-minilm").replyEmbeddings([0.1, 0.2]);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.ollama().embed().model("all-minilm").replyEmbeddings(new float[] {0.1f, 0.2f});
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.ollama().embed().model("all-minilm").replyEmbeddings(floatArrayOf(0.1f, 0.2f))
```
{{< /tab >}}
{{< /code-tabs >}}

## Request matchers

`model`, `temperature`, `seed`, `topP`, `topK`, `maxTokens`, `stream`, `userMessageContains`,
`systemMessageContains`, `promptContains`. Use the chat builder’s tool-call support to return tool requests.

## Integration with LangChain4j

```kotlin
mokksy.ollama().chat().model("llama3").userMessageContains("LangChain4j") responds { text = "Hello" }

val model = OllamaChatModel.builder()
    .baseUrl(mokksy.baseUrl())
    .modelName("llama3")
    .build()

println(model.chat("Hi from LangChain4j")) // Hello
```

## Raw stubs

| `respond.kind`                              | Path            | Fields                          |
|---------------------------------------------|-----------------|---------------------------------|
| `ollama.chat`, `ollama.chat.stream`         | `/api/chat`     | `text` or `chunks`, `toolCalls` |
| `ollama.generate`, `ollama.generate.stream` | `/api/generate` | `text` or `chunks`              |
| `ollama.embed`                              | `/api/embed`    | `embeddings`                    |
