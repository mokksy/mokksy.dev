---
title: "Mokksy: Failure Simulation"
weight: 30
build:
  render: never
---

```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "POST",
  path: "/payments",
  respond: {
    kind: "raw", status: 429,
    headers: { "Retry-After": "30" },
    body: { error: "rate_limited" },
  },
});

const response = await fetch(`${mokksy.baseUrl}/payments`, {
  method: "POST",
});
console.log(response.status, response.headers.get("retry-after")); // 429 30
```

```java
try (var mokksy = MokksyServer.start()) {
    mokksy.register("""
        {"method":"POST","path":"/payments","respond":{"kind":"raw","status":429,
            "headers":{"Retry-After":"30"},"body":{"error":"rate_limited"}
        }}
    """);

    var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/payments"))
        .POST(HttpRequest.BodyPublishers.noBody()).build();
    var reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    System.out.println(reply.statusCode()); // 429
}
```

```kotlin
MokksyServer.start().use { mokksy ->
    mokksy.register("""
        {"method":"POST","path":"/payments","respond":{"kind":"raw","status":429,
            "headers":{"Retry-After":"30"},"body":{"error":"rate_limited"}
        }}
    """.trimIndent())

    val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/payments"))
        .POST(HttpRequest.BodyPublishers.noBody()).build()
    val reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    println(reply.statusCode()) // 429
}
```
