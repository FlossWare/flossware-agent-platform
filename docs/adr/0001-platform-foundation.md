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
4. Composition root (`PlatformServices`) requires only ports used by implemented behavior:
   agent/session/interaction repositories and event publisher.
5. `AgentRuntime` loads interactions by id rather than requiring callers to pass
   redundant session + interaction snapshots.
6. `PlatformConfiguration` stays free of attribute bags, JDBC URLs, API keys, and hostnames.
7. Reserve `platform.adapter.*` packages for future adapters that implement domain ports.
8. Defer model/tool execution loops, REST, MCP, and concrete databases.

## Consequences

Platform builds require a published `flossware-agent` release. Local `mvn install` of a
sibling SNAPSHOT is not part of the supported build path. Future capabilities add ports
to the composition root when those capabilities are implemented.

## Revisit when

Adding memory, model, tool, or persistence capabilities; or PackageCloud layout changes.
