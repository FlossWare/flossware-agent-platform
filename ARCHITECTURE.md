# Architecture

## System boundary

`flossware-agent-platform` is the persistent runtime platform. It **consumes** the
domain model and ports defined by [`flossware-agent`](https://github.com/FlossWare/flossware-agent)
and must not redefine them.

```text
Clients (future REST / MCP)
        |
        v
platform.runtime (AgentRuntime, PlatformServices)
        |
        ├── uses domain types (Agent, Session, Interaction, …)
        ├── uses domain ports required by implemented behavior
        └── context.ContextAssembler → domain Context
        |
        v
platform.adapter.* (future implementations of domain ports)
```

## Versioning and dependency resolution

Per [FlossWare build-tools](https://github.com/FlossWare/build-tools):

- Project version is **X.Y** only (this project: `1.0`).
- No `-SNAPSHOT` project versions or dependencies.
- `flossware-agent` is consumed as `org.flossware:flossware-agent:1.0` from
  `https://packagecloud.io/flossware/java/maven2/`.

## What belongs where

| Concern | Repository |
| --- | --- |
| Domain entities, value objects, lifecycle, ports | `flossware-agent` |
| Runtime orchestration boundary | this platform |
| Context assembly strategy | this platform |
| Persistence (PostgreSQL, …) | `platform.adapter.persistence` (future) |
| Model providers | `platform.adapter.model` (future) |
| Tool execution | `platform.adapter.tool` (future) |
| Event transport | `platform.adapter.event` (future) |
| MCP integration | `platform.adapter.mcp` (future) |
| REST / OpenAPI | future |

## Dependency direction

1. Adapters implement `org.flossware.agent.port.*`.
2. Runtime depends on ports and domain types, not on adapter implementations.
3. Domain library has zero dependency on this platform.
4. Composition root only requires ports used by implemented operations.

## Runtime coordination (foundation)

```text
registerAgent → openSession → beginInteraction → appendUserMessage → completeInteraction
```

Context assembly is available for a future turn-execution step. Model/tool invocation
is deferred.

## Principles

- Domain transition methods are authoritative for state changes.
- Do not bypass repository ports.
- Do not introduce a second domain model.
- Infrastructure SDKs stay in adapter packages only.
- Configuration must not become a free-form junk drawer for deployment secrets.

## Initial deployment

`aio-01` is the first deployment target. Deployment configuration must not leak
into domain contracts.
