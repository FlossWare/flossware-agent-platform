# FlossWare Agent Platform

The concrete, persistent runtime platform built on [`flossware-agent`](https://github.com/FlossWare/flossware-agent).

## Purpose

This project provides the services, APIs, persistence, event processing, model/tool integrations, and deployment needed to operate persistent AI agents.

## Architectural position

```text
                 flossware-agent
              reusable contracts
                       │
                       ▼
          flossware-agent-platform
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
      REST            MCP           workers
        │              │              │
        └──────────────┼──────────────┘
                       ▼
                    adapters
          ┌────────────┼────────────┐
          ▼            ▼            ▼
     PostgreSQL      Redis       OrientDB
```

The technologies shown above are implementations, not architectural requirements.

## Core responsibilities

- Durable agent sessions
- Interaction history
- Memory lifecycle and recall
- Task/work execution
- Model/provider integration
- Tool integration
- REST APIs
- MCP integration
- Event-driven processing
- Persistence and storage adapters
- Authentication/authorization boundaries
- Observability

## Deployment

The initial deployment target is `aio-01`. The hostname is a deployment detail, not part of the platform API or domain model.

## Status

Early architecture phase. See GitHub issues for the implementation sequence.
