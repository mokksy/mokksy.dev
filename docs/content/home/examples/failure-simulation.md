---
title: "Mokksy: Failure Simulation"
weight: 30
build:
  render: never
---

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import dev.mokksy.mokksy.start
import dev.mokksy.mokksy.MokksyServer
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.runBlocking

val client = HttpClient(Java)
fun main() = runBlocking {
-->
```kotlin
// Create mock server
val mokksy = Mokksy().start()

// Simulate rate limit with Retry-After
mokksy.post {
    path("/payments")
} respondsWith {
    httpStatus = HttpStatusCode.TooManyRequests
    headers["Retry-After"] = "30"
    body = """{"error":"rate_limited","retry_after":30}"""
}

// Simulate slow response (timeout testing)
mokksy.get {
    path("/slow-report")
} respondsWith {
    delay = 5.seconds
    body = "report-data"
}

// Simulate partial failure - stream that never completes
mokksy.get {
    path("/hanging-stream")
} respondsWithStream {
    chunks += "data: started\n\n"
    // Flow never completes - client hits read timeout
}

// Call the rate-limited endpoint
val response = client.post(mokksy.baseUrl() + "/payments") {
    setBody("""{"amount":100}""")
}
println("Rate limited: ${response.status}") // 429
```
<!--- SUFFIX
}
-->
<!--- KNIT example-home-failure-01.kt -->

```java
// Create mock server
var mokksy = Mokksy.create().start();

// Simulate rate limit with Retry-After
mokksy.post(spec -> spec.path("/payments"))
    .respondsWith(response -> response
        .status(429)
        .header("Retry-After", "30")
        .body("{\"error\":\"rate_limited\",\"retry_after\":30}"));

// Simulate slow response (timeout testing)
mokksy.get(spec -> spec.path("/slow-report"))
    .respondsWith(response -> response
        .delayMillis(5_000)
        .body("report-data"));

// Simulate partial failure - stream that never completes
mokksy.get(spec -> spec.path("/hanging-stream"))
    .respondsWithStream(stream -> stream
        .chunk("data: started\n\n")
        .chunks(Stream.generate(() -> "heartbeat"))
        .delayBetweenChunksMillis(1_000));

// Call the rate-limited endpoint
var response = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/payments"))
        .POST(BodyPublishers.ofString("{\"amount\":100}"))
        .build(),
    BodyHandlers.ofString());
System.out.println("Rate limited: " + response.statusCode()); // 429
```