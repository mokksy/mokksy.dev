---
aliases:
  - /docs/ai-mocks/openai/
title: "OpenAI"
weight: 20
toc: true
summary: |-
  Mock OpenAI Chat Completions, Responses, Embeddings, and Moderations, with streaming and error simulation, from TypeScript, Kotlin, or Java.
---

Mock the [OpenAI API](https://platform.openai.com/docs/api-reference/). Set up a [client](../../mokksy/clients/) first.

## Configure the SDK

Point the official OpenAI SDK at the server, with `/v1`:

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import OpenAI from "openai";

const client = new OpenAI({
  apiKey: "test-key",
  baseURL: `${mokksy.baseUrl}/v1`,
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
var client = OpenAIOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl(mokksy.baseUrl() + "/v1")
    .build();
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val client = OpenAIOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl("${mokksy.baseUrl()}/v1")
    .build()
```
{{< /tab >}}
{{< /code-tabs >}}

## Chat Completions

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.openaiChat()
  .model("gpt-4o-mini")
  .userMessageContains("say 'Hello!'")
  .replyText("Hello!");

const result = await client.chat.completions.create({
  model: "gpt-4o-mini",
  messages: [{ role: "user", content: "Just say 'Hello!'" }],
});
console.log(result.choices[0].message.content); // Hello!
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.openai().chat()
    .model("gpt-4o-mini")
    .userMessageContains("say 'Hello!'")
    .replyText("Hello!");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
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
{{< /tab >}}
{{< /code-tabs >}}

Request matchers: `model`, `temperature`, `seed`, `topP`, `maxTokens`, `userMessageContains`,
`systemMessageContains`, `bodyContains`.

## Stream responses

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.openaiChat()
  .userMessageContains("count")
  .delayBetweenChunks(50)
  .replyStream(["One", ", two", ", three"]);

const stream = await client.chat.completions.create({
  model: "gpt-4o-mini",
  messages: [{ role: "user", content: "count to three" }],
  stream: true,
});
for await (const chunk of stream) {
  process.stdout.write(chunk.choices[0]?.delta.content ?? "");
}
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.openai().chat()
    .userMessageContains("count")
    .delayBetweenChunks(Duration.ofMillis(50))
    .replyStream(List.of("One", ", two", ", three"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.openai().chat().userMessageContains("count") respondsStream {
    chunks = listOf("One", ", two", ", three")
    delayBetweenChunks = 50.milliseconds
}

client.chat().completions().createStreaming(
    ChatCompletionCreateParams.builder()
        .model("gpt-4o-mini")
        .addUserMessage("count to three")
        .build(),
).use { response ->
    response.stream().forEach { chunk ->
        chunk.choices().firstOrNull()?.delta()?.content()?.ifPresent(::print)
    }
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Errors

```kotlin
mokksy.openai().chat().userMessageContains("boom") respondsError {
    status = 500
    body = """{"error":{"message":"The server had an error","type":"server_error"}}"""
}
```

## Responses API

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.openaiResponses().userMessageContains("weather").replyText("Sunny");
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.openai().responses().userMessageContains("weather").replyText("Sunny");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.openai().responses().userMessageContains("weather") responds {
    text = "Sunny"
}
```
{{< /tab >}}
{{< /code-tabs >}}

Matchers: `model`, `temperature`, `maxOutputTokens`, `instructionsContains`, `userMessageContains`, `inputContains`.

## Embeddings

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.openaiEmbeddings().inputContains("fox").replyEmbeddings([0.1, 0.2, 0.3]);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.openai().embeddings().inputContains("fox").replyEmbeddings(new float[] {0.1f, 0.2f, 0.3f});
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.openai().embeddings().inputContains("fox") responds {
    embeddings(listOf(0.1f, 0.2f, 0.3f))
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Moderations

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.openaiModeration()
  .inputContains("attack")
  .category("violence", 0.98, ["text"])
  .replyFlagged(true);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.openai().moderation()
    .inputContains("attack")
    .category("violence", 0.98, "text")
    .replyFlagged(true);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.openai().moderation().inputContains("attack") responds {
    flagged = true
    category("violence", 0.98, listOf("text"))
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Integration with LangChain4j

```kotlin
mokksy.openai().chat().userMessageContains("LangChain4j") responds { text = "Hello" }

val model = OpenAiChatModel.builder()
    .apiKey("test-key")
    .baseUrl("${mokksy.baseUrl()}/v1")
    .build()

println(model.chat("Hi from LangChain4j")) // Hello
```

## Integration with Spring AI

```kotlin
mokksy.openai().chat().userMessageContains("Spring AI") responds { text = "Hello" }

val chatClient = ChatClient
    .builder(
        OpenAiChatModel.builder()
            .openAiApi(OpenAiApi.builder().apiKey("test-key").baseUrl(mokksy.baseUrl()).build())
            .build(),
    ).build()

println(chatClient.prompt().user("Hi from Spring AI").call().content()) // Hello
```

Spring AI adds `/v1` itself.

## Raw stubs

| `respond.kind`       | Path                   | Fields                                                  |
|----------------------|------------------------|---------------------------------------------------------|
| `openai.chat`        | `/v1/chat/completions` | `text`, `finishReason`                                  |
| `openai.chat.stream` | `/v1/chat/completions` | `chunks`, `finishReason`                                |
| `openai.responses`, `openai.responses.stream` | `/v1/responses` | `text` for JSON, `chunks` for SSE |
| `openai.embeddings`  | `/v1/embeddings`       | `embeddings`                                            |
| `openai.moderation`  | `/v1/moderations`      | `flagged`, `categories` (`[{"name", "score", ...}]`)    |
