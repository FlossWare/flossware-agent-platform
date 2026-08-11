# ADR 0001: Platform foundation boundaries

## Status

Accepted

## Context

`flossware-agent` defines domain contracts. `flossware-agent-platform` must consume
them without duplicating domain types or embedding infrastructure SDKs.

## Decision

1. Depend on `org.flossware:flossware-agent` as the sole domain dependency.
2. Place orchestration under `platform.runtime` (`AgentRuntime`, `PlatformServices`).
3. Place context assembly under `platform.context` (uses domain `Context`).
4. Reserve `platform.adapter.*` packages for future persistence, model, tool, event,
   and MCP adapters that implement domain ports.
5. Keep `PlatformConfiguration` free of JDBC URLs, API keys, and hostnames.
6. Defer full model/tool execution loops, REST, MCP, and concrete databases.

## Consequences

Platform code is testable with in-memory port fakes. Future adapters plug in via
constructor injection on `PlatformServices.Builder`.

## Revisit when

Publishing `flossware-agent` to a shared repository changes how CI resolves the dependency.
