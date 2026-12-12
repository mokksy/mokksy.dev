---
title: "Mokksy: Simple POST"
weight: 10
build:
  render: never
---

```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "POST",
  path: "/items",
  bodyContains: ["widget"],
  respond: {
    kind: "raw", status: 201, body: { id: "42" },
    headers: { Location: "/items/42" },
  },
});

const response = await fetch(`${mokksy.baseUrl}/items`, {
  method: "POST",
  headers: { "content-type": "application/json" },
  body: JSON.stringify({ name: "widget" }),
});
console.log(await response.json()); // { id: "42" }
```

```java
try (var mokksy = MokksyServer.start()) {
    mokksy.register("""
        {"method":"POST","path":"/items","bodyContains":["widget"],"respond":{
            "kind":"raw","status":201,"body":{"id":"42"},"headers":{"Location":"/items/42"}
        }}
    """);

    var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/items"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"widget\"}"))
        .build();
    var reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    System.out.println(reply.body()); // {"id":"42"}
}
```

```kotlin
MokksyServer.start().use { mokksy ->
    mokksy.register("""
        {"method":"POST","path":"/items","bodyContains":["widget"],"respond":{
            "kind":"raw","status":201,"body":{"id":"42"},"headers":{"Location":"/items/42"}
        }}
    """.trimIndent())

    val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/items"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("""{"name":"widget"}"""))
        .build()
    val reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    println(reply.body()) // {"id":"42"}
}
```
