---
title: "First integration test"
weight: 10
toc: true
summary: |-
  Replace a real external HTTP service with Mokksy and verify your application behavior through a real client call.
---

Use Mokksy when your code normally calls an external HTTP API: payments, customer data, fraud scoring, telecom provisioning, document processing, or internal platform services.

```text
Application under test -> Mokksy -> Stubbed external HTTP API
```

## Test shape

1. Start Mokksy on a random local port.
2. Configure the application under test to use the mock server’s base URL.
3. Stub the external endpoint and response.
4. Execute the real application behavior.
5. Verify the response and the request journal.

## Example

Follow the [Quick Start](../quick-start/) for setup. The Java and Kotlin snippets run inside a test or a function, with the imports from the Quick Start.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import assert from "node:assert/strict";
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.register({
  method: "POST",
  path: "/risk/check",
  bodyContains: ["customer-123"],
  respond: { kind: "raw", status: 202, body: { decision: "review" } },
});

const response = await fetch(`${mokksy.baseUrl}/risk/check`, {
  method: "POST",
  headers: { "content-type": "application/json" },
  body: JSON.stringify({ customerId: "customer-123", amount: 2500 }),
});

assert.equal(response.status, 202);
assert.deepEqual(await response.json(), { decision: "review" });
await mokksy.verifyNoUnexpectedRequests();
await mokksy.verifyNoUnmatchedStubs();
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
try (var mokksy = MokksyServer.start()) {
    var body = "{\"decision\":\"review\"}";
    mokksy.stub(HttpStub.Method.POST, "/risk/check")
        .bodyContains("customer-123")
        .reply(new HttpStub.BodyStatus(202), body, "application/json");

    var request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/risk/check"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{\"customerId\":\"customer-123\",\"amount\":2500}"))
        .build();
    var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() != 202 || !response.body().equals(body)) {
        throw new AssertionError(response);
    }
    mokksy.verifyNoUnexpectedRequests();
    mokksy.verifyNoUnmatchedStubs();
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
MokksyServer.start().use { mokksy ->
    val body = """{"decision":"review"}"""
    mokksy.stub(HttpStub.Method.POST, "/risk/check")
        .bodyContains("customer-123")
        .reply(body, status = HttpStub.BodyStatus(202), contentType = "application/json")

    val request = HttpRequest.newBuilder(URI.create(mokksy.baseUrl() + "/risk/check"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("""{"customerId":"customer-123","amount":2500}"""))
        .build()
    val response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())

    check(response.statusCode() == 202)
    check(response.body() == body)
    mokksy.verifyNoUnexpectedRequests()
    mokksy.verifyNoUnmatchedStubs()
}
```
{{< /tab >}}
{{< /code-tabs >}}

This catches two important integration failures: your code sent the wrong request, or it did not call the dependency at all.
