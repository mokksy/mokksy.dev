---
title: "MCP"
description: "Model Context Protocol (MCP)"
weight: 50
toc: true
summary: |-
  Mock Model Context Protocol tools, resources, and prompts over Streamable HTTP with JSON, SSE, and error responses.
---

Point your [Model Context Protocol](https://modelcontextprotocol.io/) client at Mokksy to test tools, resources, and
prompts over Streamable HTTP. Your test uses a [Mokksy client](../../mokksy/clients/) to register stubs on `/mcp` or
a custom path. Stubs match JSON-RPC methods and parameters, and replies echo the request ID.

## Call a mocked tool with the TypeScript SDK

Follow the [Quick Start](../../mokksy/quick-start/) to install the TypeScript Mokksy client and Rust server. Add the
official MCP SDK to your test project.

```shell
npm install --save-dev @modelcontextprotocol/sdk
```

The example stubs the SDK handshake and a weather tool, then calls the tool through the real transport. The
`notifications/initialized` stub acknowledges the notification with HTTP 202. The GET stub returns HTTP 405 so
the SDK can proceed without a separate SSE listener.

```typescript
import assert from "node:assert/strict";
import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StreamableHTTPClientTransport } from "@modelcontextprotocol/sdk/client/streamableHttp.js";
import { LATEST_PROTOCOL_VERSION } from "@modelcontextprotocol/sdk/types.js";
import { MokksyClient, MokksyServer } from "@mokksy/mokksy";

using server = await MokksyServer.start();
const mokksy = new MokksyClient(server.baseUrl);
const path = "/mcp";

await mokksy.mcp(path).method("initialize").replyResult({
  protocolVersion: LATEST_PROTOCOL_VERSION,
  capabilities: { tools: {} },
  serverInfo: { name: "test-server", version: "1.0.0" },
});
await mokksy.mcp(path).method("notifications/initialized").replyError(202, "");
await mokksy.register({ method: "GET", path, respond: { kind: "raw", status: 405 } });
await mokksy.mcp(path).method("tools/call").toolName("weather").replyToolText("Sunny");

const client = new Client({ name: "test-client", version: "1.0.0" });
try {
  await client.connect(new StreamableHTTPClientTransport(new URL(`${mokksy.baseUrl}${path}`)));
  const result = await client.callTool({ name: "weather", arguments: {} });
  assert.deepEqual(result.content, [{ type: "text", text: "Sunny" }]);
  await mokksy.verifyNoUnexpectedRequests();
} finally {
  await client.close();
}
```

## Register MCP stubs

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.mcp().method("tools/call").toolName("weather").replyToolText("Sunny");
await mokksy.mcp().method("tools/list").replyResult({ tools: [] });
await mokksy.mcp().method("resources/read").resourceUri("file:///x")
  .replyRpcError(-32002, "Resource not found");
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.mcp().method("tools/call").toolName("weather").replyToolText("Sunny");
mokksy.mcp().method("tools/list").replyResult("{\"tools\":[]}");
mokksy.mcp().method("resources/read").resourceUri("file:///x").replyRpcError(-32002, "Resource not found");
```
{{< /tab >}}
{{< tab lang="kotlin" >}}
```kotlin
mokksy.mcp().method("tools/call").toolName("weather").replyToolText("Sunny")
mokksy.mcp().method("tools/list").replyResult("""{"tools":[]}""")
mokksy.mcp().method("resources/read").resourceUri("file:///x").replyRpcError(-32002, "Resource not found")
```
{{< /tab >}}
{{< /code-tabs >}}

Match on `method`, `toolName`, `promptName`, or `resourceUri`. Use `replyResultAsSse` to send a result as a single
SSE `message` event. Use `replyRpcError` for JSON-RPC errors and `replyError` for an HTTP status such as 500.

Mokksy matches each request independently. Stub the handshake and any other methods your client sends. For parallel
tests, give each test a separate path or [scope](../../mokksy/clients/#first-test). Server-initiated streams such as
`subscriptions/listen` are outside the mock's scope.

The TypeScript SDK tests also cover structured tool output, prompts and resources, SSE replies, and timeouts.
[See the MCP SDK tests](https://github.com/mokksy/mokksy/blob/main/typescript/examples/mcp.test.ts).

## Raw stubs

Register these reply kinds through the [HTTP admin API](../../mokksy/server/#admin-api) from any language.

| Reply kind | Fields | Response |
|------------|--------|----------|
| `mcp.result` | `result` | JSON-RPC result as JSON |
| `mcp.result.sse` | `result` | JSON-RPC result in one SSE `message` event |
| `mcp.error` | `code`, `message`, optional `data` | JSON-RPC error as JSON |
