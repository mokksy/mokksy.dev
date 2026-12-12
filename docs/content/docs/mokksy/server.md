---
title: "Standalone server"
weight: 92
toc: true
summary: |-
  Run the native Mokksy server: command line, YAML config, admin API, stub format, request matching, and scripted or live streams.
---

`mokksy` is a single Rust binary. The [clients](../clients/) start it for you in tests; you can also run it yourself
and share it between processes or machines.

## Run

On macOS or Linux, install the current source with Homebrew.

```shell
brew tap mokksy/mokksy https://github.com/mokksy/mokksy
brew install --HEAD mokksy/mokksy/mokksy
mokksy
```

To build from a checkout of the [Mokksy repository](https://github.com/mokksy/mokksy), run:

```shell
cd rust
cargo build --release
./target/release/mokksy
```

The `mokksy-server` jar is a Java launcher. It can start a bundled binary or a local build selected via `MOKKSY_BIN`.

```shell
java -jar mokksy-server.jar --port 4242
```

On startup it prints `MOKKSY_LISTENING http://<host>:<port>`.

| Option                 | Default     | Description                                          |
|------------------------|-------------|------------------------------------------------------|
| `--port N`             | `4242`      | Port to listen on. Use 0 for an ephemeral port                                    |
| `--host H`             | `127.0.0.1` | Address to bind                                      |
| `--config FILE`        | -           | YAML stubs to register before the port opens         |
| `--version` | - | Print the binary version and exit |
| `--exit-on-stdin-eof`  | off         | Stop when standard input closes (used by clients)    |

| Environment variable    | Default          | Description                                                             |
|-------------------------|------------------|-------------------------------------------------------------------------|
| `MOKKSY_CONFIG`         | -                | Same as `--config`. A missing file is a warning; with `--config` it is an error |
| `MOKKSY_MAX_BODY_BYTES` | `2097152` (2 MiB) | Request body limit. Oversized requests get `413`. Requests to mock endpoints also appear in the unmatched journal |

{{< callout type="warning" >}}
The admin API has **no authentication**. Bind to a public address only on a trusted network.
{{< /callout >}}

## Config file

```shell
mokksy --config stubs.yaml
```

```yaml
stubs:
  - name: ping
    method: GET
    path: /ping
    response:
      body: '{"response":"Pong"}'
```

A YAML entry can specify `name`, `method` (defaults to GET), `path`, and `response`. Its optional `match`
object accepts `bodyContains`, `headers`, `cookies`, and `cookiePatterns`. The `response.type` defaults to
`plain`. For `sse` and `stream` responses, supply at least one string in `response.chunks`. Each string becomes
an SSE data event for `sse`, or is sent as written for `stream`. Both respond with HTTP 200.

```yaml
stubs:
  - path: /events
    response:
      type: sse
      chunks: ["started", "ready"]
      delayBetweenChunksMs: 100
  - path: /report
    response:
      type: stream
      contentType: text/plain
      chunks: ["Hello", " world"]
      delayMs: 50
      delayBetweenChunksMs: 100
```

Use `delayMs` before the response, `delayBetweenChunksMs` between chunks, and `headers` or `contentType`
to set response headers. Mokksy loads these stubs before it opens the port. The JSON admin API uses `frames`
for SSE and `steps` for scripted streams.

## Admin API

| Endpoint                                  | Purpose                                            |
|-------------------------------------------|----------------------------------------------------|
| `GET /__mokksy/health`                    | Liveness                                           |
| `POST /__mokksy/stubs`                    | Register a stub; returns its `id`                  |
| `GET /__mokksy/stubs`                     | Registered stubs with their `matchCount`           |
| `DELETE /__mokksy/stubs/{id}`             | Remove one stub                                    |
| `DELETE /__mokksy/stubs`                  | Remove all stubs                                   |
| `GET /__mokksy/requests`                  | Journal of all received requests                   |
| `DELETE /__mokksy/requests`               | Clear the journal and match counts, keep the stubs |
| `GET /__mokksy/unmatched`                 | Requests that matched no stub                      |
| `POST /__mokksy/reset`                    | Clear stubs and journal                            |
| `GET /__mokksy/streams`                   | Open live streams                                  |
| `POST /__mokksy/streams/{id}/commands`    | Feed a live stream                                 |
| `GET /__mokksy/streams/{id}/ws`           | The same, over a WebSocket                         |

## Stub format

```shell
curl -X POST http://127.0.0.1:4242/__mokksy/stubs -H 'content-type: application/json' -d '{
  "name": "create-item",
  "method": "POST",
  "path": "/items",
  "query": {"dryRun": "true"},
  "bodyContains": ["widget"],
  "respond": {"kind": "raw", "status": 201, "body": {"id": "42"}, "headers": {"Location": "/items/42"}}
}'
```

| Field            | Description                                                          |
|------------------|----------------------------------------------------------------------|
| `path`           | Required. Request path                                               |
| `respond`        | Required. The reply, see [reply kinds](#reply-kinds)                 |
| `method`         | HTTP method; any if omitted                                          |
| `id`, `name`     | Optional unique ID and optional label                        |
| `pathIsRegex`    | Treat `path` as a regular expression that must match the whole path  |
| `headers`        | Required headers (name is case-insensitive, value exact)             |
| `query`          | Required query parameters                                            |
| `cookies`        | Required cookie values                                               |
| `cookiePatterns` | Cookies whose whole value must match a regular expression            |
| `absentCookies`  | Cookies the request must not send                                    |
| `bodyContains`   | Substrings of the raw body; all must be present                      |
| `match`          | Body matchers, see below                                             |
| `priority`       | Breaks ties between equally specific stubs; higher wins              |
| `once`           | Serve one request, then remove the stub                              |

A body matcher is `{"path": ..., "equals" | "equalsOrMissing" | "contains" | "near": ...}`. `path` is a JSON pointer extended with `*`
(any array element) and `[key=value]` filters, for example `/messages/[role=user]/content`. An empty `path` means the
whole body. A URL-encoded or multipart body is matched by field name: `/user`, `/avatar/filename`.

### Which stub wins

The most specific matching stub (the most conditions met) wins, then the higher `priority`, then the one registered
first.

A request that matches nothing gets `404`. If a stub met at least one condition, the reply includes the closest stub and its failed conditions:

```json
{"error": "no matching stub", "path": "/pong",
 "closestStub": {"id": "…", "name": "ping", "failed": ["path: expected '/ping' but was '/pong'"]}}
```

Registration fails with `400` for invalid regular expressions, incomplete matchers, and unsupported fields in a reply.

## Reply kinds

`respond.kind` selects the reply. Use `delayMs` before the reply, `chunkDelayMs` between scripted or provider stream chunks, and `headers` for extra response headers. A `content-type` header replaces the default.

| Kind                                                    | Fields                                      |
|---------------------------------------------------------|---------------------------------------------|
| `raw`                                                   | `status`, `body`, `contentType`             |
| `sse`                                                   | `frames`: `[{"event"?, "data"}]`            |
| `stream`                                                | `framing`, `steps`                          |
| `live`                                                  | `framing`                                   |
| `openai.chat`, `openai.chat.stream`                     | see [OpenAI](../../ai/openai/)                    |
| `openai.responses`, `openai.responses.stream`, `openai.embeddings`, `openai.moderation` | see [OpenAI](../../ai/openai/)               |
| `anthropic.messages`, `anthropic.messages.stream`       | see [Anthropic](../../ai/anthropic/)              |
| `gemini.generate`, `gemini.generate.stream`               | see [Gemini](../../ai/gemini/)                    |
| `ollama.chat`, `ollama.generate` (and `.stream`), `ollama.embed` | see [Ollama](../../ai/ollama/)           |
| `mcp.result`, `mcp.result.sse`, `mcp.error`             | see [MCP](../../ai/mcp/)                          |
| `a2a.result`, `a2a.error`, `a2a.stream`                 | see [A2A](../../ai/a2a/)                          |

## Scripted streams

A `stream` reply plays a script. Each step waits its own `delayMs`, then sends a chunk, sends an error frame (the
stream continues), or drops the connection mid-body. `framing` is `sse` (default), `ndjson`, or `raw`.

```json
{"path": "/events", "respond": {"kind": "stream", "steps": [
  {"chunk": "hello"},
  {"chunk": {"n": 2}, "delayMs": 200},
  {"error": "upstream failed"},
  {"abort": true, "delayMs": 50}]}}
```

## Live streams

A `live` reply holds the connection open so the test can feed it while the client reads. The stream id is returned in
the `x-mokksy-stream-id` response header and listed by `GET /__mokksy/streams`. Send commands with
`POST /__mokksy/streams/{id}/commands` or as JSON text messages on the WebSocket:

```json
{"action": "chunk", "data": "hello"}
```

`action` is `chunk`, `error`, `close`, or `abort`. The [Java and Kotlin clients](../clients/#streams) wrap this.
