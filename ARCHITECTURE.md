# Architecture

## System boundary

`flossware-agent-platform` is the persistent runtime platform. It consumes the contracts defined by `flossware-agent` and provides concrete services and adapters.

## Major boundaries

```text
Clients
  │
  ├── REST
  └── MCP
       │
       ▼
API / integration layer
       │
       ▼
Application services
       │
 ┌─────┼────────┬────────┐
 ▼     ▼        ▼        ▼
session memory   task   agent/model
 │     │        │        │
 └─────┴────────┴────────┘
              │
              ▼
            ports
              │
      ┌───────┼────────┐
      ▼       ▼        ▼
 PostgreSQL  Redis   OrientDB
```

## Principles

### REST is the external service contract

Platform capabilities that need remote access are exposed through stable REST APIs. OpenAPI is the source of truth for the HTTP contract.

### MCP is an integration boundary

MCP provides agent/tool/resource integration. MCP-specific concerns stay at the integration boundary and do not leak into the core domain library.

### Databases are implementations

PostgreSQL, pgvector, OrientDB, and other databases are adapters. The domain model does not depend on a specific database.

### Redis is an implementation

Redis may provide queues, caching, coordination, or transient state where appropriate. The architecture does not require Redis.

### Event-driven where useful

Durable state changes should produce domain/application events where asynchronous processing is beneficial. Event transport and delivery guarantees must be explicit.

### Persistent sessions are first-class

The platform owns durable sessions and interactions so a client can disconnect and later resume without losing state.

### Memory is distinct from history

Raw interaction history is preserved separately from durable memories derived from interactions. Memory provenance must point back to its source context.

### Polyglot by boundary

Different languages may be used where they provide a meaningful advantage. REST, event contracts, and other explicit interfaces provide the interoperability boundary.

## Initial deployment

`aio-01` is the first deployment target. Deployment-specific configuration belongs under deployment/configuration and must not become part of the domain contract.
