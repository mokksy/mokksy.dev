---
aliases:
  - /docs/ai-mocks/gemini/
title: "Gemini"
weight: 30
toc: true
summary: |-
  Mock Gemini generateContent and streamGenerateContent for the Google Gen AI SDK (Vertex AI and Gemini API) and LangChain4j.
---

Mock Gemini content generation. Set up a [client](../../mokksy/clients/) first.

A Gemini stub matches one concrete route, which depends on how the SDK is configured. The Kotlin DSL extensions in these examples are in `dev.mokksy.client.kt.gemini`.

## Google Gen AI SDK with Vertex AI

```kotlin
val client = Client.builder()
    .project("my-project")
    .location("us-central1")
    .credentials(GoogleCredentials.create(AccessToken.newBuilder().setTokenValue("dummy-token").build()))
    .vertexAI(true)
    .httpOptions(HttpOptions.builder().baseUrl(mokksy.baseUrl()).build())
    .build()
```

Give the stub the same project, location, and API version (`v1beta1` for this SDK):

```kotlin
mokksy.gemini().generateContent {
    apiVersion = "v1beta1"
    project = "my-project"
    location = "us-central1"
    model = "gemini-2.0-flash"
    userMessageContains("say 'Hello!'")
} responds {
    content = "Hello!"
}

val response = client.models.generateContent("gemini-2.0-flash", "Just say 'Hello!'", null)
println(response.text()) // Hello!
```

## Streaming

```kotlin
mokksy.gemini().generateContentStream {
    apiVersion = "v1beta1"
    project = "my-project"
    location = "us-central1"
    model = "gemini-2.0-flash"
    userMessageContains("count")
} respondsStream {
    responseChunks = listOf("One", ", two", ", three")
    delayBetweenChunks = 50.milliseconds
}

client.models.generateContentStream("gemini-2.0-flash", "count to three", null).use { stream ->
    stream.forEach { print(it.text()) }
}
```

Request matchers: `temperature`, `seed`, `topP`, `topK`, `maxOutputTokens(n)`, `systemMessageContains`,
`userMessageContains`.

## Java and TypeScript

The TypeScript example uses the Gemini Developer API with an API key.

Java takes the route as a string:

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import { GoogleGenAI } from "@google/genai";

const client = new GoogleGenAI({
  apiKey: "test-key",
  httpOptions: { baseUrl: mokksy.baseUrl, apiVersion: "v1beta" },
});
const model = "gemini-2.0-flash";

await mokksy.gemini(model).userMessageContains("say hello").replyText("Hello!");
const result = await client.models.generateContent({ model, contents: "Just say hello" });
console.log(result.text); // Hello!
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
var path = GeminiStub.vertexPath("v1beta1", "my-project", "us-central1", "gemini-2.0-flash", "generateContent");
mokksy.gemini().generate(path).userMessageContains("say 'Hello!'").replyText("Hello!");
```
{{< /tab >}}
{{< /code-tabs >}}

## Gemini API (API key)

With an API key the SDK calls `/v1beta/models/...`; set `path`:

```kotlin
mokksy.gemini().generateContent {
    path = "/v1beta/models/gemini-2.0-flash:generateContent"
} responds {
    content = "Hello!"
}
```

## Integration with LangChain4j

Without `project` and `location`, the stub route is `/models/<model>:generateContent`, which is what this
LangChain4j setup calls:

```kotlin
mokksy.gemini().generateContent { model = "gemini-2.5-flash" } responds { content = "Hello" }

val model = GoogleAiGeminiChatModel.builder()
    .baseUrl(mokksy.baseUrl())
    .apiKey("test-key")
    .modelName("gemini-2.5-flash")
    .build()

println(model.chat("Hi")) // Hello
```

## Raw stubs

`respond.kind` is `gemini.generate` (`text`, `finishReason`) or `gemini.generate.stream` (`chunks`, `finishReason`).
