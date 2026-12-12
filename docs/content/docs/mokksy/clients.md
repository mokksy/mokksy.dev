---
title: "Server clients"
weight: 94
toc: true
summary: |-
  Use TypeScript, Java, Kotlin, Rust, or plain HTTP to configure Mokksy and verify requests.
---

A client starts (or connects to) [the standalone Rust server](../server/), registers stubs, and reads the request journal. Your
application keeps using the real provider SDK.

The server clients are `dev.mokksy.client.kt.MokksyServer` (Kotlin) and `dev.mokksy.client.MokksyServer` (Java).

## Install

To use the Rust-backed JVM clients from a source checkout, [build the Rust binary](../server/#run) and publish the
JVM modules to your local Maven repository.

```shell
cd jvm
./gradlew publishToMavenLocal
```

Add `mavenLocal()` to your Gradle repositories and set `mokksyVersion` to the version in the source checkout’s
`jvm/gradle.properties`.

{{< code-tabs >}}
{{< tab lang="java" >}}
```kotlin
// Java, no Kotlin runtime needed
testImplementation("dev.mokksy.aimocks:mokksy-client:$mokksyVersion")
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// Kotlin Multiplatform: JVM and macOS arm64
testImplementation("dev.mokksy.aimocks:mokksy-client-kotlin:$mokksyVersion")
```
{{< /tab >}}
{{< /code-tabs >}}

The JVM clients bring the `mokksy-server` launcher jar as a dependency. Set `MOKKSY_BIN` to your Rust build if the jar has no bundled binary for your platform.

For TypeScript, follow the [Quick Start](../quick-start/#set-up-mokksy). The client package is `@mokksy/mokksy`
and runs on Node.js 24 or later. For full tests using official SDKs, see the
[TypeScript conformance examples](https://github.com/mokksy/mokksy/tree/main/typescript/examples).

## First test

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);

await mokksy.openaiChat().model("gpt-4o").userMessageContains("hello").replyText("Hi there");

// Point the OpenAI SDK at `${mokksy.baseUrl}/v1` and run your code.

await mokksy.verifyNoUnexpectedRequests();
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
import dev.mokksy.client.MokksyServer;

try (var mokksy = MokksyServer.start()) {
    mokksy.openai().chat().model("gpt-4o").userMessageContains("hello").replyText("Hi there");

    // point the OpenAI SDK at mokksy.baseUrl() + "/v1" and run your code

    mokksy.verifyNoUnexpectedRequests();
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
import dev.mokksy.client.kt.MokksyServer
import dev.mokksy.client.kt.responds
import dev.mokksy.client.kt.start

MokksyServer.start().use { mokksy ->
    mokksy.openai().chat().model("gpt-4o").userMessageContains("hello") responds {
        text = "Hi there"
    }

    // point the OpenAI SDK at mokksy.baseUrl() + "/v1" and run your code

    mokksy.verifyNoUnexpectedRequests()
}
```
{{< /tab >}}
{{< /code-tabs >}}

In Kotlin, every call that talks to the server is `suspend`.

When tests share a server, give each test a `scope()` and use the scope’s base URL. Each scope has its own stubs and request journal. Server-wide stubs can serve as fallbacks. Call `reset()` on the scope during cleanup.

## Which server binary runs

The JVM clients use the first one they find:

1. `-Dmokksy.bin` or `MOKKSY_BIN`
2. `rust/target/{debug,release}/mokksy` in the working directory or its parents
3. the one inside `mokksy-server.jar`, unpacked to the temp directory
4. `mokksy` on `PATH`

## Remote server

Connect to a server that is already running. This also works from common (non-JVM) Kotlin code.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
const mokksy = await MokksyClient.connect("http://127.0.0.1:4242");
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
var mokksy = MokksyServer.connect("http://127.0.0.1:4242");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val mokksy = MokksyServer.connect("http://127.0.0.1:4242")
```
{{< /tab >}}
{{< /code-tabs >}}

A remote server keeps running after the client disconnects. Use the same version of server and client.

## Python and Rust

Start the [standalone Rust server](../server/#run) on port 4242. Python tests can use any HTTP library to register
stubs and inspect the request journal. This example uses the standard library.

```python
import json
from urllib.request import Request, urlopen

base_url = "http://127.0.0.1:4242"
stub = {
    "method": "GET",
    "path": "/ping",
    "respond": {"kind": "raw", "body": "pong"},
}
register = Request(
    f"{base_url}/__mokksy/stubs",
    data=json.dumps(stub).encode("utf-8"),
    headers={"Content-Type": "application/json"},
    method="POST",
)
with urlopen(register, timeout=5) as response:
    assert response.status == 201

with urlopen(f"{base_url}/ping", timeout=5) as response:
    assert response.read() == b"pong"
```

Rust tests can use the generated [`mokksy-client` crate](https://github.com/mokksy/mokksy/tree/main/rust/crates/mokksy-client)
for the admin API. Both Python and Rust suites can also load [YAML stubs](../server/#config-file) when starting the server.

## Verification

| Method                         | Does                                                         |
|--------------------------------|--------------------------------------------------------------|
| `verifyNoUnexpectedRequests()` | Fails if any request matched no stub                         |
| `verifyNoUnmatchedStubs()`     | Fails if any registered stub never matched                   |
| `requests()`                   | All received requests                                        |
| `unmatchedRequests()`          | Requests that matched no stub                                |
| `removeStub(id)`               | Removes one stub                                             |
| `reset()`                      | Clears stubs and journal                                     |

## Errors

Reply with any status and body to test error handling:

```kotlin
mokksy.openai().chat().userMessageContains("boom") respondsError {
    status = 429
    body = """{"error":{"message":"Rate limit reached","type":"rate_limit_error"}}"""
}
```

In Java and TypeScript: `.replyError(429, body, "application/json")`.

## Any other HTTP request

The typed builders create `POST` stubs for provider APIs. For other methods or matchers (query, cookies, priority,
response headers), register the [stub JSON](../server/#stub-format) directly:

```kotlin
mokksy.register("""{"method":"GET","path":"/ping","respond":{"kind":"raw","body":"pong"}}""")
```

## Streams

Java and Kotlin can script a stream, including mid-stream errors and dropped connections:

```kotlin
mokksy.stream("/events").replyScript(
    StreamScript()
        .chunk("hello")
        .error("upstream failed", 200.milliseconds)
        .abort(50.milliseconds),
)
```

Or hold it open and feed it from the test:

```kotlin
mokksy.stream("/live").replyLive()
// your client sends POST /live and starts reading, then:
val live = mokksy.awaitLiveStream("/live", 5.seconds)
live.chunk("hello")
live.close()
```
