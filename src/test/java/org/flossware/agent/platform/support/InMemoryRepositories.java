package org.flossware.agent.platform.support;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.artifact.Artifact;
import org.flossware.agent.domain.event.DomainEvent;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.ArtifactId;
import org.flossware.agent.domain.id.Identifiers.InteractionId;
import org.flossware.agent.domain.id.Identifiers.MemoryId;
import org.flossware.agent.domain.id.Identifiers.ModelId;
import org.flossware.agent.domain.id.Identifiers.ProviderId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.id.Identifiers.TaskId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.memory.Memory;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.model.ModelDescriptor;
import org.flossware.agent.domain.model.ModelRequest;
import org.flossware.agent.domain.model.ModelResponse;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.task.Task;
import org.flossware.agent.domain.tool.ToolDefinition;
import org.flossware.agent.domain.tool.ToolInvocation;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.ArtifactRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.MemoryRepository;
import org.flossware.agent.port.ModelProvider;
import org.flossware.agent.port.SessionRepository;
import org.flossware.agent.port.TaskRepository;
import org.flossware.agent.port.ToolExecutor;

/** Test-only in-memory adapters. Not production infrastructure. */
public final class InMemoryRepositories {
    private InMemoryRepositories() {}

    public static final class Agents implements AgentRepository {
        private final Map<AgentId, Agent> store = new ConcurrentHashMap<>();
        @Override public Agent save(Agent agent) { store.put(agent.id(), agent); return agent; }
        @Override public Optional<Agent> findById(AgentId id) { return Optional.ofNullable(store.get(id)); }
        @Override public void delete(AgentId id) { store.remove(id); }
    }

    public static final class Sessions implements SessionRepository {
        private final Map<SessionId, Session> store = new ConcurrentHashMap<>();
        @Override public Session save(Session session) { store.put(session.id(), session); return session; }
        @Override public Optional<Session> findById(SessionId id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Session> findByAgentId(AgentId agentId) {
            return store.values().stream().filter(s -> s.agentId().equals(agentId)).toList();
        }
        @Override public void delete(SessionId id) { store.remove(id); }
    }

    public static final class Interactions implements InteractionRepository {
        private final Map<InteractionId, Interaction> store = new ConcurrentHashMap<>();
        @Override public Interaction save(Interaction interaction) {
            store.put(interaction.id(), interaction); return interaction;
        }
        @Override public Optional<Interaction> findById(InteractionId id) {
            return Optional.ofNullable(store.get(id));
        }
        @Override public List<Interaction> findBySessionId(SessionId sessionId) {
            return store.values().stream().filter(i -> i.sessionId().equals(sessionId)).toList();
        }
    }

    public static final class Memories implements MemoryRepository {
        private final Map<MemoryId, Memory> store = new ConcurrentHashMap<>();
        @Override public Memory save(Memory memory) { store.put(memory.id(), memory); return memory; }
        @Override public Optional<Memory> findById(MemoryId id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Memory> findByAgentId(AgentId agentId) {
            return store.values().stream().filter(m -> m.agentId().equals(agentId)).toList();
        }
        @Override public List<Memory> findBySessionId(SessionId sessionId) {
            return store.values().stream()
                    .filter(m -> m.sessionId().map(sessionId::equals).orElse(false)).toList();
        }
        @Override public void delete(MemoryId id) { store.remove(id); }
    }

    public static final class Tasks implements TaskRepository {
        private final Map<TaskId, Task> store = new ConcurrentHashMap<>();
        @Override public Task save(Task task) { store.put(task.id(), task); return task; }
        @Override public Optional<Task> findById(TaskId id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Task> findByAgentId(AgentId agentId) {
            return store.values().stream().filter(t -> t.agentId().equals(agentId)).toList();
        }
        @Override public void delete(TaskId id) { store.remove(id); }
    }

    public static final class Artifacts implements ArtifactRepository {
        private final Map<ArtifactId, Artifact> store = new ConcurrentHashMap<>();
        @Override public Artifact save(Artifact artifact) { store.put(artifact.id(), artifact); return artifact; }
        @Override public Optional<Artifact> findById(ArtifactId id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Artifact> findByAgentId(AgentId agentId) {
            return store.values().stream().filter(a -> a.agentId().equals(agentId)).toList();
        }
        @Override public List<Artifact> findBySessionId(SessionId sessionId) {
            return store.values().stream()
                    .filter(a -> a.sessionId().map(sessionId::equals).orElse(false)).toList();
        }
        @Override public void delete(ArtifactId id) { store.remove(id); }
    }

    public static final class RecordingEvents implements EventPublisher {
        private final List<DomainEvent> published = new CopyOnWriteArrayList<>();
        @Override public void publish(DomainEvent event) { published.add(event); }
        public List<DomainEvent> published() { return List.copyOf(published); }
    }

    public static final class StubModel implements ModelProvider {
        private final ProviderId id = ProviderId.of("stub");
        @Override public ProviderId providerId() { return id; }
        @Override public List<ModelDescriptor> listModels() {
            return List.of(ModelDescriptor.of(ModelId.of("stub-model"), id));
        }
        @Override public Optional<ModelDescriptor> findModel(ModelId modelId) {
            return listModels().stream().filter(m -> m.id().equals(modelId)).findFirst();
        }
        @Override public ModelResponse complete(ModelRequest request) {
            return ModelResponse.of(Message.of(MessageRole.ASSISTANT, "stub-reply"));
        }
    }

    public static final class StubTools implements ToolExecutor {
        @Override public ToolInvocation execute(ToolDefinition definition, ToolInvocation invocation) {
            return invocation.complete("{\"ok\":true}", true);
        }
    }
}
