---
draft: true
title: "Stubbing responses"
weight: 20
toc: true
summary: |-
  Learn how to stub HTTP responses in Mokksy. Define custom body content, status codes, and headers with the Kotlin DSL or Java API.
---
Mokksy supports all HTTP verbs. Here are some examples.

For the TypeScript examples, start the Rust server and create a client using the [Quick Start](../quick-start/).

## GET request

<!--- CLEAR -->
<!--- INCLUDE
import dev.mokksy.mokksy.Mokksy
import dev.mokksy.mokksy.MokksyServer
import dev.mokksy.mokksy.ServerConfiguration
import dev.mokksy.mokksy.StubConfiguration
import dev.mokksy.mokksy.post
import dev.mokksy.mokksy.start
import io.kotest.matchers.equals.beEqual
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.withCharsetIfNeeded
import io.ktor.sse.ServerSentEvent
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.contentType
import io.ktor.serialization.jackson.jackson
import io.ktor.serialization.kotlinx.json.json
import com.fasterxml.jackson.annotation.JsonProperty
import kotlinx.coroutines.sync.Semaphore
import org.junit.jupiter.api.Test

class ReadmeTest {
    data class JacksonInput(
        @param:JsonProperty val name: String,
    )

    data class JacksonOutput(
        @param:JsonProperty("pikka-hi")
        val greeting: String,
    )

    val mokksy: MokksyServer = Mokksy(verbose = true).start()
    val client: HttpClient =
        HttpClient {
            install(DefaultRequest) {
                url(mokksy.baseUrl())
            }
            install(ContentNegotiation) {
                json()
            }
        }
-->
<!--- INCLUDE
  @Test
  suspend fun testGet() {
-->

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/ping",
  headers: { Foo: "bar" },
  respond: { kind: "raw", body: { response: "Pong" } },
});

const response = await fetch(`${mokksy.baseUrl}/ping`, {
  headers: { Foo: "bar" },
});
assert.equal(response.status, 200);
assert.deepEqual(await response.json(), { response: "Pong" });
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
// given
var expectedResponse = "{\"response\": \"Pong\"}";

mokksy.get(spec -> {
    spec.path("/ping");
    spec.containsHeader("Foo", "bar");
}).respondsWith(builder -> builder.body(expectedResponse));

// when
var response = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/ping"))
        .header("Foo", "bar")
        .GET()
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

// then
assertThat(response.statusCode()).isEqualTo(200);
assertThat(response.body()).isEqualTo(expectedResponse);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// given
val expectedResponse =
  // language=json
  """
    {
        "response": "Pong"
    }
    """.trimIndent()

mokksy.get {
  path = beEqual("/ping")
  containsHeader("Foo", "bar")
} respondsWith {
  body = expectedResponse
}

// when
val result = client.get("/ping") {
  headers.append("Foo", "bar")
}

// then
result.status shouldBe HttpStatusCode.OK
result.bodyAsText() shouldBe expectedResponse
```
{{< /tab >}}
{{< /code-tabs >}}

When the request does not match - Mokksy server returns `404 (Not Found)`:

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
const notFound = await fetch(`${mokksy.baseUrl}/ping`, {
  headers: { Foo: "baz" },
});
assert.equal(notFound.status, 404);
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
// Request without the required header → 404
var notFound = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/ping"))
        .header("Foo", "baz")
        .GET()
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

assertThat(notFound.statusCode()).isEqualTo(404);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val notFoundResult = client.get("/ping") {
  headers.append("Foo", "baz")
}

notFoundResult.status shouldBe HttpStatusCode.NotFound
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

## POST request

<!--- INCLUDE
  @Test
  suspend fun testPost() {
-->

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "POST",
  path: "/things",
  match: [{ path: "/id", equals: "42" }],
  respond: {
    kind: "raw", status: 201, body: { id: "42", name: "thing-42" },
    headers: { Location: "/things/42" },
  },
});

const response = await fetch(`${mokksy.baseUrl}/things`, {
  method: "POST",
  headers: { "content-type": "application/json" },
  body: JSON.stringify({ id: "42" }),
});
assert.equal(response.status, 201);
assert.equal(response.headers.get("location"), "/things/42");
assert.deepEqual(await response.json(), { id: "42", name: "thing-42" });
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
// given
var expectedBody = "{\"id\":\"42\",\"name\":\"thing-42\"}";

mokksy.post(spec -> {
    spec.path("/things");
    spec.bodyContains("\"42\"");
}).respondsWith(builder -> builder
    .body(expectedBody)
    .status(201)
    .header("Location", "/things/42")
    .header("Foo", "bar"));

// when
var response = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/things"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{\"id\":\"42\"}"))
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

// then
assertThat(response.statusCode()).isEqualTo(201);
assertThat(response.body()).isEqualTo(expectedBody);
assertThat(response.headers().firstValue("Location")).hasValue("/things/42");
assertThat(response.headers().firstValue("Foo")).hasValue("bar");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
// given
val id = Random.nextInt()
val expectedResponse =
  // language=json
  """
    {
        "id": "$id",
        "name": "thing-$id"
    }
    """.trimIndent()

mokksy.post {
  path = beEqual("/things")
  bodyContains("\"$id\"")
} respondsWith {
  body = expectedResponse
  httpStatus = HttpStatusCode.Created
  headers {
    // type-safe builder style
    append(HttpHeaders.Location, "/things/$id")
  }
  headers += "Foo" to "bar" // list style
}

// when
val result =
  client.post("/things") {
    headers.append("Content-Type", "application/json")
    setBody(
      // language=json
      """
      {
          "id": "$id"
      }
      """.trimIndent(),
    )
  }

// then
result shouldNotBeNull {
  status shouldBe HttpStatusCode.Created
  bodyAsText() shouldBe expectedResponse
  headers["Location"] shouldBe "/things/$id"
  headers["Foo"] shouldBe "bar"
}
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

## Typed request body

When the request body type is known at compile time, use the **reified** overloads to let the compiler infer the type —
no explicit `::class` argument required:

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
record CreateItemRequest(String name, int quantity) {}
record CreateItemResponse(String message) {}
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
@Serializable
@JvmRecord
data class CreateItemRequest(val name: String, val quantity: Int)

@Serializable
@JvmRecord
data class CreateItemResponse(val message: String)
```
{{< /tab >}}
{{< /code-tabs >}}

### Reified overloads

<!--- INCLUDE
  @Test
  suspend fun testReified() {
-->

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
record CreateItemRequest(String name, int quantity) {}

mokksy.post(
    CreateItemRequest.class,
    spec -> spec
        .path("/items")
        .bodyMatchesPredicate(request -> "widget".equals(request.name()))
).respondsWith(builder -> builder
    .body("{\"message\":\"Hello, widget!\"}")
    .status(201)
    .header("Foo", "bar"));

var response = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/items"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"widget\",\"quantity\":3}"))
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

assertThat(response.statusCode()).isEqualTo(201);
assertThat(response.body()).isEqualTo("{\"message\":\"Hello, widget!\"}");
assertThat(response.headers().firstValue("Foo")).hasValue("bar");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val itemName = "Widget"

mokksy.post<CreateItemRequest>(name = "create-item") {
  path("/items")
  bodyMatchesPredicate("name should match") { it?.name == itemName }
} respondsWith {
  body = CreateItemResponse("Hello, $itemName!")
  httpStatus = HttpStatusCode.Created
  headers += "Foo" to "bar"
}

val result =
  client.post("/items") {
    contentType(ContentType.Application.Json)
    setBody(CreateItemRequest(itemName, quantity = 3))
  }

result shouldNotBeNull {
  status shouldBe HttpStatusCode.Created
  headers["Foo"] shouldBe "bar"
  body<CreateItemResponse>().message shouldBe "Hello, $itemName!"
}
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

Reified overloads are provided for all HTTP verbs (`get`, `post`, `put`, `delete`, `patch`, `head`,
`options`) and the generic `method` function. Two overloads exist per verb: one taking an optional
stub name (`name: String? = null`) and one taking a [`StubConfiguration`](../request-matching/#stub-specificity).

The deserialized request body is accessible inside the response lambda as `request.body()`.

### Explicit Class token

When the type is determined at runtime or when you want an explicit name on the stub,
pass a `kotlin.reflect.KClass` / `java.lang.Class` token using the named `requestType` parameter:

<!--- INCLUDE
  @Test
  suspend fun testKClass() {
-->

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
mokksy.post(
    CreateItemRequest.class,
    spec -> spec
        .path("/items/validated")
        .bodyMatchesPredicate(
            "name=widget and quantity>=5",
            request -> "widget".equals(request.name()) && request.quantity() >= 5
        )
).respondsWith(builder -> builder.body("accepted").status(201));

var accepted = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/items/validated"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"widget\",\"quantity\":10}"))
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

assertThat(accepted.statusCode()).isEqualTo(201);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.post(requestType = CreateItemRequest::class) {
  path("/items/validated")
  bodyMatchesPredicate("name=widget and quantity>=5") {
    it?.name == "widget" && (it.quantity) >= 5
  }
} respondsWith {
  body = "accepted"
  httpStatus = HttpStatusCode.Created
}

val accepted =
  client.post("/items/validated") {
    contentType(ContentType.Application.Json)
    setBody(CreateItemRequest("widget", quantity = 10))
  }

accepted.status shouldBe HttpStatusCode.Created
accepted.bodyAsText() shouldBe "accepted"
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

Java supports typed request bodies too. Pass the request class token directly, as shown in the
Java tabs above, and use the Kotlin examples as the canonical shape for typed request-body
matching.

Deserialization uses Ktor's `ContentNegotiation` plugin. For projects that use Jackson instead of
`kotlinx.serialization`, create the server with `MokksyJackson.create()` (Java API) —
see [Jackson support](#jackson-support) below.

When no stub matches and verbose mode is on (`Mokksy(verbose = true)`), Mokksy logs the closest
partial match and its failed conditions to help diagnose the mismatch.

### Jackson support

By default, Mokksy uses `kotlinx.serialization` for request body deserialization. Java and Kotlin projects
that prefer [Jackson](https://github.com/FasterXML/jackson) can configure the server with Ktor's Jackson content negotiation.
In the example below `JacksonInput` is deserialized from the request body,
and `JacksonOutput` is serialized to response body.

<!--- INCLUDE
  @Test
  suspend fun testJackson() {
-->

{{< code-tabs >}}
{{< tab lang="kotlin" >}}
```kotlin
val jacksonMokksy =
  MokksyServer(
    configuration =
      ServerConfiguration(
        verbose = true,
        contentNegotiationConfigurer = {
          it.jackson { findAndRegisterModules() }
        },
      ),
  ).apply { start() }

val jacksonClient =
  HttpClient(Java) {
    install(ContentNegotiation) {
      jackson()
    }
    install(DefaultRequest) {
      url(jacksonMokksy.baseUrl())
    }
  }

jacksonMokksy
  .post(requestType = JacksonInput::class) {
    path = beEqual("/jackson")
  }.respondsWith(JacksonOutput::class) {
    val input = request.body()
    body = JacksonOutput("Hello, ${input.name}")
  }

val result =
  jacksonClient.post("/jackson") {
    contentType(ContentType.Application.Json)
    setBody(JacksonInput("Bob"))
  }

result.status shouldBe HttpStatusCode.OK
result.bodyAsText() shouldBe """{"pikka-hi":"Hello, Bob"}"""

jacksonMokksy.verifyNoUnexpectedRequests()
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

For Java-first projects that prefer Jackson, use `MokksyJackson.create()`:

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
import dev.mokksy.MokksyJackson;

// Default Jackson ObjectMapper
Mokksy mokksy = MokksyJackson.create();
mokksy.start();
```
{{< /tab >}}
{{< /code-tabs >}}

To customize the `ObjectMapper`, pass a configuration lambda:

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.mokksy.MokksyJackson;

Mokksy mokksy = MokksyJackson.create(ObjectMapper::findAndRegisterModules);
mokksy.start();
```
{{< /tab >}}
{{< /code-tabs >}}

## Status-only responses

Use `respondsWithStatus` when the test only needs to verify a status code — no body needed.
It's an infix function, so it reads naturally next to the stub definition:

<!--- INCLUDE
  @Test
  suspend fun testRespondsWithStatus() {
-->

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "DELETE",
  path: "/accounts/42",
  respond: { kind: "raw", status: 204 },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(spec -> spec.path("/status-only"))
    .respondsWithStatus(204);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get { path("/ping") } respondsWithStatus HttpStatusCode.NoContent

val response = client.get("/ping")

response.status shouldBe HttpStatusCode.NoContent
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

## One-time stubs

Use a one-time stub when only the first matching request should receive the response. The Rust server uses `once: true` in the stub JSON.

<!--- INCLUDE
  @Test
  suspend fun testEventuallyRemove() {
-->

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.register({
  method: "GET",
  path: "/token",
  once: true,
  respond: { kind: "raw", body: { token: "test-token" } },
});
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.get(StubConfiguration.once("single-use"), spec -> spec.path("/once"))
    .respondsWith(response -> response.body("First and only response"));

var first = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/once"))
        .GET()
        .build(),
    HttpResponse.BodyHandlers.ofString()
);
assertThat(first.statusCode()).isEqualTo(200);

var second = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/once"))
        .GET()
        .build(),
    HttpResponse.BodyHandlers.ofString()
);
assertThat(second.statusCode()).isEqualTo(404);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.get(
  configuration =
    StubConfiguration(
      name = "single-use",
      eventuallyRemove = true,
    ),
) {
  path("/once")
} respondsWith {
  body = "First and only response"
}

client.get("/once").status shouldBe HttpStatusCode.OK
client.get("/once").status shouldBe HttpStatusCode.NotFound
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->

## Run code when a request is matched

`respondsWith { ... }` and `respondsWithStream { ... }` are lambdas. Mokksy evaluates the lambda
for the matched request immediately before it builds the response, so you can inspect test state,
coordinate concurrent code, or build a response from the incoming request.

Use this for assertions that must happen at the moment the dependency is called. In this example,
the response lambda checks a coroutine `Semaphore` before returning the response:

<!--- INCLUDE
  @Test
  suspend fun testResponseLambdaCanInspectTestState() {
-->

{{< code-tabs >}}
{{< tab lang="java" >}}
```java
var semaphore = new Semaphore(0);

mokksy.post(spec -> spec.path("/jobs"))
    .respondsWith(response -> {
        assertThat(semaphore.availablePermits()).isZero();
        response.status(202).body("accepted");
        semaphore.release();
    });

var result = httpClient.send(
    HttpRequest.newBuilder()
        .uri(URI.create(mokksy.baseUrl() + "/jobs"))
        .POST(HttpRequest.BodyPublishers.noBody())
        .build(),
    HttpResponse.BodyHandlers.ofString()
);

assertThat(result.statusCode()).isEqualTo(202);
assertThat(result.body()).isEqualTo("accepted");
assertThat(semaphore.availablePermits()).isEqualTo(1);
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
val semaphore = Semaphore(permits = 1, acquiredPermits = 1)

mokksy.post {
  path("/jobs")
} respondsWith {
  semaphore.availablePermits shouldBe 0
  body = "accepted"
  httpStatus = HttpStatusCode.Accepted
  semaphore.release()
}

val response = client.post("/jobs")

response.status shouldBe HttpStatusCode.Accepted
response.bodyAsText() shouldBe "accepted"
semaphore.availablePermits shouldBe 1
```
{{< /tab >}}
{{< /code-tabs >}}

<!--- INCLUDE
  }
-->
<!--- SUFFIX
}
-->
<!--- KNIT example-mokksy-stubbing-01.kt -->
