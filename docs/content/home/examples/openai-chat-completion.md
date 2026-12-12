---
title: "Mokksy: OpenAI Chat Completion"
weight: 25
build:
  render: never
---

```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";
import OpenAI from "openai";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.openaiChat()
  .model("gpt-4o-mini")
  .userMessageContains("say 'Hello!'")
  .replyText("Hello!");

const client = new OpenAI({
  apiKey: "test-key",
  baseURL: `${mokksy.baseUrl}/v1`,
});
const result = await client.chat.completions.create({
  model: "gpt-4o-mini",
  messages: [{ role: "user", content: "Just say 'Hello!'" }],
});
console.log(result.choices[0].message.content); // Hello!
```

```java
// Start one mock server for the suite. Call mokksy.close() after all tests.
var mokksy = MokksyServer.start();

// Stub a chat completion
mokksy.openai().chat()
    .model("gpt-4o-mini")
    .userMessageContains("say 'Hello!'")
    .replyText("Hello!");

// Use the official OpenAI SDK
var client = OpenAIOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl(mokksy.baseUrl() + "/v1")
    .build();

var result = client.chat().completions().create(
    ChatCompletionCreateParams.builder()
        .model("gpt-4o-mini")
        .addUserMessage("Just say 'Hello!'")
        .build());

System.out.println(result.choices().get(0).message().content().get()); // Hello!
```

```kotlin
// Start one mock server for the suite. Call mokksy.close() after all tests.
val mokksy = MokksyServer.start()

// Stub a chat completion
mokksy.openai().chat()
    .model("gpt-4o-mini")
    .userMessageContains("say 'Hello!'") responds {
    text = "Hello!"
}

// Use the official OpenAI SDK
val client = OpenAIOkHttpClient.builder()
    .apiKey("test-key")
    .baseUrl("${mokksy.baseUrl()}/v1")
    .build()

val result = client.chat().completions().create(
    ChatCompletionCreateParams.builder()
        .model("gpt-4o-mini")
        .addUserMessage("Just say 'Hello!'")
        .build())

println(result.choices().first().message().content().get()) // Hello!
```
