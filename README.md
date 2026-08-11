# FlossWare Agent Platform

The concrete runtime platform built on [`flossware-agent`](https://github.com/FlossWare/flossware-agent).

## Purpose

Provides services, adapters, and (later) APIs to operate persistent AI agents.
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

* planned — not implemented in the foundation PR
```

## Build

Requires JDK 21+ and a locally installed `flossware-agent` (`mvn install` in that repo)
until the library is published to a shared Maven repository.

```bash
# from flossware-agent
mvn install

# from flossware-agent-platform
mvn test
```

## Package layout

```text
org.flossware.agent.platform
├── config       PlatformConfiguration
├── context      ContextAssembler
├── runtime      AgentRuntime, PlatformServices
└── adapter      persistence | model | tool | event | mcp  (boundaries only for now)
```

## Status

Foundation phase: project structure, dependency on `flossware-agent`, runtime
boundary, adapter package markers, and tests. See GitHub issues for next steps.
