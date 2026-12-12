---
title: "Mokksy: Streaming Response"
weight: 20
build:
  render: never
---

```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "GET",
  path: "/stream",
  respond: {
    kind: "stream", framing: "raw",
    steps: [{ chunk: "Hello" }, { chunk: " World", delayMs: 50 }],
  },
});

const response = await fetch(`${mokksy.baseUrl}/stream`);
for await (const chunk of response.body!.pipeThrough(new TextDecoderStream())) {
  process.stdout.write(chunk); // Hello World
}
```

```java
try (var mokksy = MokksyServer.start()) {
    mokksy.register("""
        {"method":"GET","path":"/stream","respond":{"kind":"stream","framing":"raw",
            "steps":[{"chunk":"Hello"},{"chunk":" World","delayMs":50}]
        }}
    """);

    var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/stream"))
        .GET().build();
    var reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    System.out.println(reply.body()); // Hello World
}
```

```kotlin
MokksyServer.start().use { mokksy ->
    mokksy.register("""
        {"method":"GET","path":"/stream","respond":{"kind":"stream","framing":"raw",
            "steps":[{"chunk":"Hello"},{"chunk":" World","delayMs":50}]
        }}
    """.trimIndent())

    val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/stream"))
        .GET().build()
    val reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    println(reply.body()) // Hello World
}
```
