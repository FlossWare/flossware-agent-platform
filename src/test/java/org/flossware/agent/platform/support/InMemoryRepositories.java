package org.flossware.agent.platform.support;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.event.DomainEvent;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.InteractionId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.SessionRepository;

/** Test-only in-memory adapters for ports used by the foundation runtime. */
public final class InMemoryRepositories {

    private InMemoryRepositories() {
    }

    public static final class Agents implements AgentRepository {
        private final Map<AgentId, Agent> store = new ConcurrentHashMap<>();

        @Override
        public Agent save(Agent agent) {
            store.put(agent.id(), agent);
            return agent;
        }

        @Override
        public Optional<Agent> findById(AgentId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public void delete(AgentId id) {
            store.remove(id);
        }
    }

    public static final class Sessions implements SessionRepository {
        private final Map<SessionId, Session> store = new ConcurrentHashMap<>();

        @Override
        public Session save(Session session) {
            store.put(session.id(), session);
            return session;
        }

        @Override
        public Optional<Session> findById(SessionId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Session> findByAgentId(AgentId agentId) {
            return store.values().stream().filter(s -> s.agentId().equals(agentId)).toList();
        }

        @Override
        public void delete(SessionId id) {
            store.remove(id);
        }
    }

    public static final class Interactions implements InteractionRepository {
        private final Map<InteractionId, Interaction> store = new ConcurrentHashMap<>();

        @Override
        public Interaction save(Interaction interaction) {
            store.put(interaction.id(), interaction);
            return interaction;
        }

        @Override
        public Optional<Interaction> findById(InteractionId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Interaction> findBySessionId(SessionId sessionId) {
            return store.values().stream().filter(i -> i.sessionId().equals(sessionId)).toList();
        }
    }

    public static final class RecordingEvents implements EventPublisher {
        private final List<DomainEvent> published = new CopyOnWriteArrayList<>();

        @Override
        public void publish(DomainEvent event) {
            published.add(event);
        }

        public List<DomainEvent> published() {
            return List.copyOf(published);
        }
    }
}
