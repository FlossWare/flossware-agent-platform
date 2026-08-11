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
        ├── uses domain ports (repositories, ModelProvider, ToolExecutor, EventPublisher)
        └── context.ContextAssembler → domain Context
        |
        v
platform.adapter.* (future implementations of those ports)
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
| Persistence (PostgreSQL, …) | `platform.adapter.persistence` |
| Model providers (Anthropic, OpenAI, …) | `platform.adapter.model` |
| Tool execution | `platform.adapter.tool` |
| Event transport | `platform.adapter.event` |
| MCP integration | `platform.adapter.mcp` |
| REST / OpenAPI | future (issue #4) |

See also the domain library [ARCHITECTURE.md](https://github.com/FlossWare/flossware-agent/blob/main/ARCHITECTURE.md).

## Dependency direction

Dependencies point **inward** toward domain contracts:

1. Adapters implement `org.flossware.agent.port.*`.
2. Runtime depends on ports and domain types, not on adapter implementations.
3. Domain library has zero dependency on this platform.

## Runtime coordination (target flow)

```text
Session → Interaction → Context → ModelProvider → ToolExecutor → DomainEvents → persistence
```

The foundation provides session/interaction lifecycle coordination and context
assembly. Model/tool turn execution is deferred.

## Principles

- Do not mutate domain objects in place; use domain transition methods.
- Do not bypass repository ports.
- Do not introduce a second domain model.
- Infrastructure SDKs stay in adapter packages only.
- Databases, Redis, and MCP are implementations, not architectural requirements.

## Initial deployment

`aio-01` is the first deployment target. Deployment configuration must not leak
into domain contracts.
