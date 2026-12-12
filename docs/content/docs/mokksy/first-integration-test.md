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

Follow the [Quick Start](../quick-start/) for setup. Each example defines a small risk client to represent the application code. The Java and Kotlin snippets run inside a test or a function, with the imports from the Quick Start.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import assert from "node:assert/strict";
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

function riskClient(baseUrl: string) {
  return {
    check(customerId: number, amount: number) {
      return fetch(`${baseUrl}/risk/check`, {
        method: "POST",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({ customerId, amount }),
      });
    },
  };
}

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

const stubId = await mokksy.register({
  method: "POST",
  path: "/risk/check",
  match: [
    { path: "/customerId", equals: 123 },
    { path: "/amount", equals: 2500 },
  ],
  respond: { kind: "raw", status: 202, body: { decision: "review" } },
});

const response = await riskClient(mokksy.baseUrl).check(123, 2500);

assert.equal(response.status, 202);
assert.deepEqual(await response.json(), { decision: "review" });
await mokksy.verifyNoUnexpectedRequests();
assert.equal((await mokksy.requests(stubId)).length, 1);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
record RiskClient(String baseUrl) {
    HttpResponse<String> check(int customerId, int amount) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(baseUrl + "/risk/check"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(
                "{\"customerId\":%d,\"amount\":%d}".formatted(customerId, amount)))
            .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }
}

try (var mokksy = MokksyServer.start()) {
    var body = "{\"decision\":\"review\"}";
    var stub = mokksy.stub(HttpStub.Method.POST, "/risk/check")
        .matchEquals("/customerId", "123")
        .matchEquals("/amount", "2500")
        .reply(new HttpStub.BodyStatus(202), body, "application/json");

    var response = new RiskClient(mokksy.baseUrl()).check(123, 2500);

    if (response.statusCode() != 202 || !response.body().equals(body)) {
        throw new AssertionError(response);
    }
    mokksy.verifyNoUnexpectedRequests();
    if (stub.matchCount() != 1) {
        throw new AssertionError("Expected one matching risk request");
    }
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
class RiskClient(private val baseUrl: String) {
    fun check(customerId: Int, amount: Int): HttpResponse<String> {
        val request = HttpRequest.newBuilder(URI.create(baseUrl + "/risk/check"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString("""{"customerId":$customerId,"amount":$amount}"""))
            .build()
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
    }
}

MokksyServer.start().use { mokksy ->
    val body = """{"decision":"review"}"""
    val stub = mokksy.stub(HttpStub.Method.POST, "/risk/check")
        .matchEquals("/customerId", "123")
        .matchEquals("/amount", "2500")
        .reply(body, status = HttpStub.BodyStatus(202), contentType = "application/json")

    val response = RiskClient(mokksy.baseUrl()).check(123, 2500)

    check(response.statusCode() == 202)
    check(response.body() == body)
    mokksy.verifyNoUnexpectedRequests()
    check(stub.matchCount() == 1)
}
```
{{< /tab >}}
{{< /code-tabs >}}

This catches two important integration failures: your code sent the wrong request, or it did not call the dependency at all.
