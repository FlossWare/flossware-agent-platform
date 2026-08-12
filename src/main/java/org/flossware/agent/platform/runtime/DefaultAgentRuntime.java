package org.flossware.agent.platform.runtime;

import java.util.Map;
import java.util.Objects;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.event.DomainEvent;
import org.flossware.agent.domain.event.EventType;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.InteractionId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.SessionRepository;

/**
 * Default runtime: drives domain lifecycle via the repositories and event publisher
 * required by the implemented session/interaction operations.
 */
public final class DefaultAgentRuntime implements AgentRuntime {

    private final AgentRepository agents;
    private final SessionRepository sessions;
    private final InteractionRepository interactions;
    private final EventPublisher events;

    public DefaultAgentRuntime(AgentRepository agents,
                               SessionRepository sessions,
                               InteractionRepository interactions,
                               EventPublisher events) {
        this.agents = Objects.requireNonNull(agents, "agents");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.interactions = Objects.requireNonNull(interactions, "interactions");
        this.events = Objects.requireNonNull(events, "events");
    }

    @Override
    public Agent registerAgent(String name, String description) {
        return agents.save(Agent.create(name, description));
    }

    @Override
    public Session openSession(AgentId agentId) {
        Agent agent = agents.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown agent: " + agentId.value()));
        if (!agent.status().isUsable()) {
            throw new IllegalStateException("Agent is not usable: " + agent.status());
        }
        Session saved = sessions.save(Session.create(agentId).activate());
        events.publish(DomainEvent.of(EventType.SESSION_STARTED, agentId, saved.id(),
                Map.of("state", saved.state().name())));
        return saved;
    }

    @Override
    public Session loadSession(SessionId sessionId) {
        return sessions.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown session: " + sessionId.value()));
    }

    @Override
    public Interaction beginInteraction(SessionId sessionId) {
        Session session = loadSession(sessionId);
        if (!session.state().isResumable()) {
            throw new IllegalStateException("Session is not resumable: " + session.state());
        }
        Interaction saved = interactions.save(Interaction.start(sessionId));
        events.publish(DomainEvent.of(EventType.INTERACTION_STARTED, session.agentId(), sessionId,
                Map.of("interactionId", saved.id().value())));
        return saved;
    }

    @Override
    public Interaction appendUserMessage(InteractionId interactionId, Message userMessage) {
        Objects.requireNonNull(userMessage, "userMessage");
        if (userMessage.role() != MessageRole.USER) {
            throw new IllegalArgumentException("Expected USER role, got " + userMessage.role());
        }
        Interaction interaction = loadInteraction(interactionId);
        requireSessionExists(interaction.sessionId());
        Interaction updated = interaction.appendMessage(userMessage);
        return interactions.save(updated);
    }

    @Override
    public Interaction completeInteraction(InteractionId interactionId) {
        Interaction interaction = loadInteraction(interactionId);
        Session session = requireSessionExists(interaction.sessionId());
        Interaction completed = interaction.complete();
        Interaction saved = interactions.save(completed);
        events.publish(DomainEvent.of(EventType.INTERACTION_COMPLETED, session.agentId(),
                saved.sessionId(), Map.of("interactionId", saved.id().value())));
        return saved;
    }

    private Interaction loadInteraction(InteractionId interactionId) {
        return interactions.findById(interactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown interaction: " + interactionId.value()));
    }

    private Session requireSessionExists(SessionId sessionId) {
        return sessions.findById(sessionId)
                .orElseThrow(() -> new IllegalStateException(
                        "Interaction references unknown session: " + sessionId.value()));
    }
}
