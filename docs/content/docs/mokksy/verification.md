---
draft: true
title: "Verification and request journal"
weight: 40
toc: true
summary: |-
  Verify your tests with Mokksy. Catch unmatched requests and unused stubs with the request journal.
---
Mokksy provides two complementary verification methods that check opposite sides of the stub/request contract.

The [standalone server clients](../clients/) support these checks too. When sharing the Rust server, run verification on each test’s scope.

## Verify all stubs were triggered

`verifyNoUnmatchedStubs()` fails if any registered stub was never matched by an incoming request.
Use this to catch stubs you set up but that were never actually called — a sign the code under test took
a different path than expected.

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import dev.mokksy.mokksy.MokksyServer
import dev.mokksy.mokksy.start

val mokksy: MokksyServer = Mokksy(verbose = true).start()
fun main() {
-->
{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.verifyNoUnmatchedStubs();
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
// Fails if any stub has never been matched
mokksy.verifyNoUnmatchedStubs();
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// Fails if any stub has never been matched
mokksy.verifyNoUnmatchedStubs()
```
{{< /tab >}}
{{< /code-tabs >}}

> **Note:** Be careful when running tests in parallel against a single `MokksyServer` instance.
> Some stubs might be unmatched when one test completes. Avoid calling this in `@AfterEach`/`@AfterTest`
> unless each test owns its own server instance.

## Verify no unexpected requests arrived

`verifyNoUnexpectedRequests()` fails if any HTTP request arrived at the server but no stub matched it.
These requests are recorded in the `RequestJournal` and reported together.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.verifyNoUnexpectedRequests();
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
// Fails if any request arrived with no matching stub
mokksy.verifyNoUnexpectedRequests();
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// Fails if any request arrived with no matching stub
mokksy.verifyNoUnexpectedRequests()
```
{{< /tab >}}
{{< /code-tabs >}}
<!--- SUFFIX
}
-->
<!--- KNIT example-mokksy-verification-01.kt -->

## Recommended AfterEach setup

Always run `verifyNoUnexpectedRequests()` in `@AfterEach` to catch requests that arrived but
matched no stub. For `verifyNoUnmatchedStubs()`, the right placement depends on your fixture strategy:

- **Per-test instance** (`@TestInstance(Lifecycle.PER_METHOD)` or a fresh server per test): call
  both checks in `@AfterEach` — every stub registered during that test should have been matched
  before the server is torn down.
- **Shared instance** (`@TestInstance(Lifecycle.PER_CLASS)` or a companion-object server): call
  `verifyNoUnmatchedStubs()` in `@AfterAll`, immediately before `shutdown()`. Calling it after
  each individual test would falsely report stubs registered for _later_ tests as unmatched.

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import io.kotest.matchers.equals.beEqual
import io.kotest.matchers.shouldBe
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
-->

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyTest {

    private final Mokksy mokksy = Mokksy.create().start();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void testSomething() throws Exception {
        mokksy.get(spec -> spec.path("/hi"))
            .respondsWith(response -> response
                .delayMillis(100)
                .body("Hello"));

        var response = httpClient.send(
            HttpRequest.newBuilder()
                .uri(URI.create(mokksy.baseUrl() + "/hi"))
                .GET()
                .build(),
            HttpResponse.BodyHandlers.ofString()
        );

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("Hello");
    }

    @AfterEach
    void afterEach() {
        mokksy.verifyNoUnexpectedRequests();
    }

    @AfterAll
    void afterAll() {
        mokksy.verifyNoUnmatchedStubs();
        mokksy.shutdown();
    }
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MyTest {

  val mokksy = Mokksy(verbose = true)
  lateinit var client: HttpClient

  @BeforeAll
  suspend fun setup() {
    mokksy.startSuspend()
    mokksy.awaitStarted() // port() and baseUrl() are safe after this point
    client = HttpClient {
      install(DefaultRequest) {
        url(mokksy.baseUrl())
      }
    }
  }

  @Test
  suspend fun testSomething() {
    mokksy.get {
      path("/hi")
    } respondsWith {
      delay = 100.milliseconds // wait 100ms, then reply
      body = "Hello"
    }

    // when
    val response = client.get("/hi")

    // then
    response.status shouldBe HttpStatusCode.OK
    response.bodyAsText() shouldBe "Hello"
  }

  @AfterEach
  fun afterEach() {
    mokksy.verifyNoUnexpectedRequests()
  }

  @AfterAll
  suspend fun afterAll() {
    client.close()
    mokksy.verifyNoUnmatchedStubs() // shared instance: check once, after all tests ran
    mokksy.shutdownSuspend()
  }
}
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- KNIT example-mokksy-verification-02.kt -->

## Inspecting unmatched items

Use the `find*` variants to retrieve the unmatched items directly for custom assertions:

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import dev.mokksy.mokksy.MokksyServer
import dev.mokksy.mokksy.start
import dev.mokksy.mokksy.StubHandle
import dev.mokksy.mokksy.request.RecordedRequest
import dev.mokksy.mokksy.request.RequestSpecification

val mokksy: MokksyServer = Mokksy(verbose = true).start()
fun main() {
-->
{{< code-tabs >}}
{{< tab lang="java" >}}
```java
// List<RecordedRequest> - HTTP requests with no matching stub
var unmatchedRequests = mokksy.findAllUnexpectedRequests();

// List<StubHandle> - stubs that were never triggered
var unmatchedStubs = mokksy.findAllUnmatchedStubs();
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// List<RecordedRequest> — HTTP requests with no matching stub
val unmatchedRequests: List<RecordedRequest> = mokksy.findAllUnexpectedRequests()

// List<RecordedRequest> — matched requests, populated only in JournalMode.FULL
val matchedRequests: List<RecordedRequest> = mokksy.findAllMatchedRequests()

// List<StubHandle> — stubs that were never triggered
val unmatchedStubs: List<StubHandle> = mokksy.findAllUnmatchedStubs()
```
{{< /tab >}}
{{< /code-tabs >}}
<!--- SUFFIX
}
-->
<!--- KNIT example-mokksy-verification-03.kt -->

`StubHandle` and `RecordedRequest` answer different questions:

- `StubHandle` identifies a registered stub. It exposes the optional stub `name`, `matchCount()`,
  and verification helpers such as `verifyCalled()`. It does not contain HTTP request details.
- `RecordedRequest` is the request journal entry. It captures the incoming request `method`,
  `uri`, `headers`, whether it `matched` a stub, and `bodyAsText` when Mokksy can safely read the
  request body as text.

Use `StubHandle` when you need to verify that a known stub was called. Use `RecordedRequest` when
you need to inspect what the client actually sent, especially for unexpected requests.

## Request journal

Mokksy records incoming requests in a `RequestJournal`. The recording mode is controlled by `JournalMode` in
`ServerConfiguration`:

- **JournalMode.NONE** - Disables request recording entirely. `findAllUnexpectedRequests()`, `findAllMatchedRequests()`, and `verifyNoUnexpectedRequests()` throw `IllegalStateException`.
- **JournalMode.LEAN** _(default)_ – Records only requests with no matching stub. Lower overhead; sufficient for
  `verifyNoUnexpectedRequests()`.
- **JournalMode.FULL** - Records all incoming requests, both matched and unmatched.

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.JournalMode
import dev.mokksy.mokksy.MokksyServer
import dev.mokksy.mokksy.ServerConfiguration
-->
{{< code-tabs >}}
{{< tab lang="kotlin" >}}
```kotlin
val mokksy = MokksyServer(
  configuration = ServerConfiguration(
    journalMode = JournalMode.FULL,
  ),
)
```
{{< /tab >}}
{{< /code-tabs >}}
<!--- KNIT example-mokksy-verification-04.kt -->

Call `resetMatchState()` between scenarios to clear stub match state and the journal:

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import dev.mokksy.mokksy.MokksyServer
import dev.mokksy.mokksy.start
import kotlin.test.AfterTest

class ResetTest {
    val mokksy: MokksyServer = Mokksy(verbose = true).start()
-->
{{< code-tabs >}}
{{< tab lang="java" >}}
```java
@AfterEach
void afterEach() {
    mokksy.resetMatchState();
}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
@AfterTest
fun afterEach() {
  mokksy.resetMatchState()
}
```
{{< /tab >}}
{{< /code-tabs >}}
<!--- SUFFIX
}
-->
<!--- KNIT example-mokksy-verification-05.kt -->

> **Note:** Stubs configured with `eventuallyRemove = true` are permanently removed from the registry
> on first match and cannot be re-armed by `resetMatchState()`. Re-register them before the next scenario.
