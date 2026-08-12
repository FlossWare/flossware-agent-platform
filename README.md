# FlossWare Agent Platform

The concrete runtime platform built on [`flossware-agent`](https://github.com/FlossWare/flossware-agent).

## Purpose

Provides runtime orchestration and (later) adapters/APIs to operate persistent AI agents.
Domain types and ports come from `flossware-agent`; this repository does **not**
redefine Agent, Session, Interaction, Memory, Task, Model, Tool, or Event.

## Architectural position

```text
                 flossware-agent
              domain + ports
                       |
                       v
          flossware-agent-platform
              runtime + adapters
                       |
        +--------------+--------------+
        v              v              v
      REST*          MCP*          workers*
        |              |              |
        +--------------+--------------+
                       v
                    adapters*
          (PostgreSQL, Redis, providers, ...)

* planned — not implemented in the foundation
```

## Versioning

FlossWare projects use **X.Y** versions only (no `X.Y.Z`, no `-SNAPSHOT`), as enforced by
[`build-tools`](https://github.com/FlossWare/build-tools).

This project is **1.0**. It depends on released `org.flossware:flossware-agent:1.0`
from the FlossWare PackageCloud repository.

## Build

Requires JDK 21+.

```bash
mvn clean verify
```

Dependencies resolve from [PackageCloud FlossWare Java](https://packagecloud.io/flossware/java)
(`https://packagecloud.io/flossware/java/maven2/`).

## Package layout

```text
org.flossware.agent.platform
├── config       PlatformConfiguration
├── context      ContextAssembler
├── runtime      AgentRuntime, PlatformServices
└── adapter      persistence | model | tool | event | mcp  (boundaries only)
```

## Status

Foundation phase: project structure, dependency on released `flossware-agent`, session/
interaction runtime boundary, context assembly, adapter package markers, and tests.
See GitHub issues for next steps.
