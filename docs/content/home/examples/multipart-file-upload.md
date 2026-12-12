---
title: "Mokksy: Multipart File Upload"
weight: 15
build:
  render: never
---

```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "POST",
  path: "/upload",
  match: [
    { path: "/description", equals: "Mokksy upload" },
    { path: "/avatar/filename", equals: "photo.bin" },
  ],
  respond: { kind: "raw", body: "file-upload-ok" },
});

const form = new FormData();
form.set("description", "Mokksy upload");
form.set("avatar", new Blob(["expected"]), "photo.bin");

const response = await fetch(`${mokksy.baseUrl}/upload`, {
  method: "POST", body: form,
});
console.log(await response.text()); // file-upload-ok
```

```java
try (var mokksy = MokksyServer.start()) {
    mokksy.register("""
        {"method":"POST","path":"/upload","match":[
            {"path":"/description","equals":"Mokksy upload"},
            {"path":"/avatar/filename","equals":"photo.bin"}
        ],"respond":{"kind":"raw","body":"file-upload-ok"}}
    """);

    // Point the client under test at mokksy.baseUrl().
    // It should send a multipart form with the matching fields.
}
```

```kotlin
MokksyServer.start().use { mokksy ->
    mokksy.register("""
        {"method":"POST","path":"/upload","match":[
            {"path":"/description","equals":"Mokksy upload"},
            {"path":"/avatar/filename","equals":"photo.bin"}
        ],"respond":{"kind":"raw","body":"file-upload-ok"}}
    """.trimIndent())

    // Point the client under test at mokksy.baseUrl().
    // It should send a multipart form with the matching fields.
}
```
