---
draft: true
title: "Failure simulation"
weight: 60
toc: true
summary: |-
  Simulate delayed responses, hanging streams, timeout paths, rate limits, retry-after responses, and malformed streaming data.
---

Production HTTP clients need more than happy-path JSON. Use these patterns to verify retries, backoff, timeouts, stream parsing, and fallback behavior.

For the TypeScript examples, start the Rust server and create a client using the [Quick Start](../quick-start/).

## Delayed response

Use `delay` when the server should accept the request but wait before sending the response.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/slow",
  respond: { kind: "raw", delayMs: 2_000, body: "eventually-ok" },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/slow"))
    .respondsWith(response -> response
        .delayMillis(2_000)
        .body("eventually-ok"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get {
  path("/slow")
} respondsWith {
  delay = 2.seconds
  body = "eventually-ok"
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Delayed chunks

Use `delayBetweenChunks` when the response should arrive incrementally and the client must process partial data.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/slow-stream",
  respond: {
    kind: "stream", framing: "raw",
    steps: [{ chunk: "first\n" }, { chunk: "second\n", delayMs: 500 }],
  },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/slow-stream"))
    .respondsWithStream(stream -> stream
        .delayBetweenChunksMillis(500)
        .chunk("first\n")
        .chunk("second\n"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get {
  path("/slow-stream")
} respondsWithStream {
  delayBetweenChunks = 500.milliseconds
  chunks += "first\n"
  chunks += "second\n"
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Hanging request or stream

Use a stream that never completes when you need to verify client-side read timeouts, cancellation, or reconnect behavior.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/never-finishes",
  respond: { kind: "live", framing: "sse" },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/never-finishes"))
    .respondsWithSseStream(stream -> stream
        .chunks(Stream.generate(() -> SseEvent.data("heartbeat")))
        .delayBetweenChunksMillis(1_000));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get {
  path("/never-finishes")
} respondsWithSseStream {
  flow = flow {
    emit(ServerSentEvent(data = "started"))
    awaitCancellation()
  }
}
```
{{< /tab >}}
{{< /code-tabs >}}

Use this with a short client timeout to verify timeout handling.

## Retry-after and rate limiting

Return `429 Too Many Requests` with `Retry-After` when the client should back off and retry later.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "POST",
  path: "/payments",
  respond: {
    kind: "raw", status: 429,
    headers: { "Retry-After": "30" },
    body: { error: "rate_limited" },
  },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.post(spec -> spec.path("/payments"))
    .respondsWith(response -> response
        .status(429)
        .header("Retry-After", "30")
        .body("{\"error\":\"rate_limited\"}"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.post {
  path("/payments")
} respondsWith {
  httpStatus = HttpStatusCode.TooManyRequests
  headers += HttpHeaders.RetryAfter to "30"
  body = """{"error":"rate_limited"}"""
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Malformed SSE

Send malformed event-stream data when you need to test parser failures and fallback behavior.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/malformed-sse",
  respond: {
    kind: "stream", framing: "raw",
    headers: { "Content-Type": "text/event-stream" },
    steps: [{ chunk: "data: {invalid json}\n\n" }],
  },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/malformed-events"))
    .respondsWithStream(stream -> stream
        .contentType("text/event-stream")
        .chunk("data: valid\n\n")
        .chunk("this is not a valid event frame"));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get {
  path("/malformed-events")
} respondsWithStream {
  contentType = ContentType.Text.EventStream
  chunks += "data: valid\n\n"
  chunks += "this is not a valid event frame"
}
```
{{< /tab >}}
{{< /code-tabs >}}

## Partial failure

Send only part of the expected response when the client must handle incomplete transfers or timeout after partial data.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/partial-stream",
  respond: {
    kind: "stream", framing: "raw",
    steps: [{ chunk: "first\n" }, { abort: true, delayMs: 50 }],
  },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/statement"))
    .respondsWithStream(stream -> stream
        .chunk("header\n")
        .chunk("row-1\n")
        .delayBetweenChunksMillis(250));
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get {
  path("/statement")
} respondsWithStream {
  chunks += "header\n"
  chunks += "row-1\n"
  delayBetweenChunks = 250.milliseconds
}
```
{{< /tab >}}
{{< /code-tabs >}}

Keep the client timeout lower than the full expected transfer time to verify partial-data handling.
