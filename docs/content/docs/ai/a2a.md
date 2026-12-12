---
aliases:
  - /docs/ai-mocks/a2a/
title: "A2A Protocol"
description: "Agent2Agent (A2A) Protocol"
weight: 60
toc: true
summary: |-
  Mock Agent2Agent (A2A) agents: agent cards, messages, tasks, and streaming, with a typed Kotlin DSL over the 1.0.0 models.
---

Mock an [Agent2Agent (A2A)](https://a2a-protocol.org/latest/specification/) agent. Set up a [client](../../mokksy/clients/)
first. JSON-RPC stubs match the method name and payload. The Kotlin DSL and `a2a-client` use the **1.0.0** models.

## Kotlin DSL

`A2aMock` serves one agent under its own URL prefix, so tests can share a server:

```kotlin
val a2a = A2aMock(mokksy)
// a2a.baseUrl() is the agent's URL

a2a.sendMessage() responds {
    message(Message("m-2", Role.AGENT, listOf(Part.text("Hello from the agent"))))
}

val client = A2AClientFactory.create(a2a.baseUrl())
val reply = client.sendMessage(
    SendMessageParams(Message("m-1", Role.USER, listOf(Part.text("Hi")))),
)
println(reply.result)
client.close()

a2a.verifyNoUnexpectedRequests()
```

## Operations

| DSL                                  | Reply block                                          |
|--------------------------------------|------------------------------------------------------|
| `agentCard()`                        | `card`, `delay`                                      |
| `getExtendedAgentCard()`             | `card`, `delay`                                      |
| `sendMessage()`                      | `task { }` or `message(...)`, `error`, `id`, `delay` |
| `getTask()`, `cancelTask()`          | `result`, `error`, `id`, `delay`                     |
| `sendMessageStreaming()`             | `responseFlow`, `delayBetweenChunks`, `delay`        |
| `subscribeToTask()`                  | `responseFlow`, `delayBetweenChunks`, `delay`        |
| `createTaskPushNotificationConfig()` | `result`, `error`, `id`, `delay`                     |
| `getTaskPushNotificationConfig()`    | `result`, `error`, `id`, `delay`                     |

The server does not send push notifications: it never initiates webhook calls.

## Errors

```kotlin
a2a.getTask() responds {
    error = JsonRpcError(ErrorCodes.TASK_NOT_FOUND, "Task not found")
}
```

## Streaming

```kotlin
a2a.sendMessageStreaming() responds {
    responseFlow = flowOf(
        StreamResponse.of(TaskStatusUpdateEvent("task-1", "ctx-1", TaskStatus(TaskState.TASK_STATE_WORKING))),
        StreamResponse.of(TaskStatusUpdateEvent("task-1", "ctx-1", TaskStatus(TaskState.TASK_STATE_COMPLETED))),
    )
    delayBetweenChunks = 50.milliseconds
}
```

The flow is collected when the stub is registered, so it must be finite.

## Java and TypeScript

Java accepts JSON strings and TypeScript accepts objects. `a2a()` serves `POST /`; `a2a(path)` uses another path.

{{< code-tabs >}}
{{< tab lang="typescript" >}}
```typescript
await mokksy.a2a().method("SendMessage").replyResult({ task: { id: "t1" } });
await mokksy.a2a().method("GetTask").replyRpcError(-32001, "Task not found");
await mokksy.a2a()
  .method("SendStreamingMessage")
  .delayBetweenChunks(50)
  .replyEvents([{ statusUpdate: { taskId: "t1" } }]);
await mokksy.agentCard({ name: "Test agent" }); // GET /.well-known/agent-card.json
```
{{< /tab >}}
{{< tab lang="java" >}}
```java
mokksy.a2a().method("SendMessage").replyResult("{\"task\":{\"id\":\"t1\"}}");
mokksy.a2a().method("GetTask").replyRpcError(-32001, "Task not found");
mokksy.a2a()
    .method("SendStreamingMessage")
    .delayBetweenChunks(Duration.ofMillis(50))
    .replyEvents(List.of("{\"statusUpdate\":{\"taskId\":\"t1\"}}"));
mokksy.agentCard("", "{\"name\":\"Test agent\"}"); // GET /.well-known/agent-card.json
```
{{< /tab >}}
{{< /code-tabs >}}

## Raw stubs

| `respond.kind` | Fields                                      |
|----------------|---------------------------------------------|
| `a2a.result`   | `result`, `id` (default: the request's id)  |
| `a2a.error`    | `code`, `message`, `data`                   |
| `a2a.stream`   | `events`, `bare` (send events unwrapped)    |
