---
title: "Quick Start (5 minutes)"
weight: 5
slug: quick-start
toc: true
summary: |-
  Install Mokksy, start a local HTTP mock server, and run a first deterministic integration test in minutes.
---

This guide gets you from an empty test to a local HTTP mock server. You will stub one endpoint, call it through a real HTTP client, and verify the response.

## Set up Mokksy

For TypeScript, use Node.js 24 or later and the [standalone Rust server](../server/#run). Put the `mokksy` binary on `PATH` or set `MOKKSY_BIN` to its location. Clone the [Mokksy repository](https://github.com/mokksy/mokksy) and add its TypeScript client to your Node project as shown below. The example uses an ES module (`.mts`).

For Java or Kotlin, follow the [JVM client setup](../clients/#install) and add the corresponding client dependency.
The examples below all start the Rust server.

```shell
npm install --save-dev /path/to/mokksy/typescript/mokksy
```

## Stub and call an HTTP endpoint

Start Mokksy before the system under test creates its HTTP client, register the expected stub, then call the endpoint through a real HTTP client.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import assert from "node:assert/strict";
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "GET",
  path: "/accounts/42",
  respond: { kind: "raw", body: { id: "42", status: "active" } },
});

const response = await fetch(`${mokksy.baseUrl}/accounts/42`);
assert.equal(response.status, 200);
assert.deepEqual(await response.json(), { id: "42", status: "active" });
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
import dev.mokksy.client.HttpStub;
import dev.mokksy.client.MokksyServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

class MockTest {
    public static void main(String[] args) throws Exception {
        var body = "{\"id\":\"42\",\"status\":\"active\"}";
        try (var mokksy = MokksyServer.start()) {
            mokksy.stub(HttpStub.Method.GET, "/accounts/42")
                .reply(new HttpStub.BodyStatus(200), body, "application/json");

            var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/accounts/42"))
                .GET().build();
            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200 || !response.body().equals(body)) {
                throw new AssertionError(response);
            }
        }
    }
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
import dev.mokksy.client.kt.HttpStub
import dev.mokksy.client.kt.MokksyServer
import dev.mokksy.client.kt.start
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

suspend fun main() {
    val body = """{"id":"42","status":"active"}"""
    MokksyServer.start().use { mokksy ->
        mokksy.stub(HttpStub.Method.GET, "/accounts/42")
            .reply(body, contentType = "application/json")

        val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/accounts/42"))
            .GET().build()
        val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200)
        check(response.body() == body)
    }
}
```
{{< /tab >}}
{{< /code-tabs >}}

Save the TypeScript example as `mock-test.mts` and run `node mock-test.mts`. For Python or Rust tests, see [Python and Rust](../clients/#python-and-rust).

## What this proves

- Your test talks to a real HTTP server.
- The external service is replaced by Mokksy.
- The response is deterministic and can run in CI without API keys or access to the external service.

Next, build a complete [first integration test](../first-integration-test/) or test a [streaming API](../server/#scripted-streams).
