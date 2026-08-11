# ADR 0001: Platform foundation boundaries

## Status

Accepted

## Context

`flossware-agent` defines domain contracts. `flossware-agent-platform` must consume
them without duplicating domain types or embedding infrastructure SDKs.

FlossWare [`build-tools`](https://github.com/FlossWare/build-tools) enforces release-only
X.Y versions (`^\d+\.\d+$`), no SNAPSHOT project versions, and no SNAPSHOT dependencies.

## Decision

1. Depend on released `org.flossware:flossware-agent:1.0` (X.Y), resolved from PackageCloud.
2. Project version is `1.0` (X.Y), not `0.1.0-SNAPSHOT`.
3. Apply the same maven-enforcer release rules used by `build-tools` / `diskwipe-java`.
4. Place orchestration under `platform.runtime` (`AgentRuntime`, `PlatformServices`).
5. Place context assembly under `platform.context` (uses domain `Context`).
6. Reserve `platform.adapter.*` packages for future persistence, model, tool, event,
   and MCP adapters that implement domain ports.
7. Keep `PlatformConfiguration` free of JDBC URLs, API keys, and hostnames.
8. Defer full model/tool execution loops, REST, MCP, and concrete databases.

## Consequences

Platform builds require a published `flossware-agent` release. Local `mvn install` of a
sibling SNAPSHOT is not part of the supported build path.

## Revisit when

`flossware-agent` major version changes, or PackageCloud repository layout changes.
