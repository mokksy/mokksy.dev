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

    var boundary = "mokksy-upload";
    var form = String.join("\r\n",
        "--" + boundary,
        "Content-Disposition: form-data; name=\"description\"", "", "Mokksy upload",
        "--" + boundary,
        "Content-Disposition: form-data; name=\"avatar\"; filename=\"photo.bin\"",
        "Content-Type: application/octet-stream", "", "expected",
        "--" + boundary + "--", "");
    var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/upload"))
        .header("Content-Type", "multipart/form-data; boundary=" + boundary)
        .POST(HttpRequest.BodyPublishers.ofString(form))
        .build();
    var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    System.out.println(response.body()); // file-upload-ok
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

    val boundary = "mokksy-upload"
    val form = listOf(
        "--$boundary",
        """Content-Disposition: form-data; name="description"""", "", "Mokksy upload",
        "--$boundary",
        """Content-Disposition: form-data; name="avatar"; filename="photo.bin"""",
        "Content-Type: application/octet-stream", "", "expected",
        "--$boundary--", "",
    ).joinToString("\r\n")
    val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/upload"))
        .header("Content-Type", "multipart/form-data; boundary=$boundary")
        .POST(HttpRequest.BodyPublishers.ofString(form))
        .build()
    val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    println(response.body()) // file-upload-ok
}
```
