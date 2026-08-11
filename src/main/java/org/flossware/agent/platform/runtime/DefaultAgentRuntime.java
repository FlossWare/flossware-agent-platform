package org.flossware.agent.platform.runtime;

import java.util.Objects;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.event.DomainEvent;
import org.flossware.agent.domain.event.EventType;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.SessionRepository;
import org.flossware.agent.platform.config.PlatformConfiguration;

/**
 * Default runtime: drives domain lifecycle via repositories and event publisher.
 * Does not call {@link org.flossware.agent.port.ModelProvider} or
 * {@link org.flossware.agent.port.ToolExecutor} yet — those are wired for a
 * future turn-execution step.
 */
public final class DefaultAgentRuntime implements AgentRuntime {
    private final PlatformConfiguration configuration;
    private final AgentRepository agents;
    private final SessionRepository sessions;
    private final InteractionRepository interactions;
    private final EventPublisher events;

    public DefaultAgentRuntime(PlatformConfiguration configuration,
                               AgentRepository agents,
                               SessionRepository sessions,
                               InteractionRepository interactions,
                               EventPublisher events) {
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.agents = Objects.requireNonNull(agents, "agents");
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.interactions = Objects.requireNonNull(interactions, "interactions");
        this.events = Objects.requireNonNull(events, "events");
    }

    @Override
    public Agent registerAgent(String name, String description) {
        Agent agent = Agent.create(name, description);
        // No dedicated AGENT_* EventType in flossware-agent yet; persistence is the record.
        return agents.save(agent);
    }

    @Override
    public Session openSession(AgentId agentId) {
        Agent agent = agents.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown agent: " + agentId.value()));
        if (!agent.status().isUsable()) {
            throw new IllegalStateException("Agent is not usable: " + agent.status());
        }
        Session session = Session.create(agentId).activate();
        Session saved = sessions.save(session);
        events.publish(DomainEvent.of(EventType.SESSION_STARTED, agentId, saved.id(),
                java.util.Map.of("state", saved.state().name())));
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
        Interaction interaction = Interaction.start(sessionId);
        Interaction saved = interactions.save(interaction);
        events.publish(DomainEvent.of(EventType.INTERACTION_STARTED, session.agentId(), sessionId,
                java.util.Map.of("interactionId", saved.id().value())));
        return saved;
    }

    @Override
    public Interaction appendUserMessage(SessionId sessionId, Interaction interaction, Message userMessage) {
        Objects.requireNonNull(interaction, "interaction");
        Objects.requireNonNull(userMessage, "userMessage");
        if (userMessage.role() != MessageRole.USER) {
            throw new IllegalArgumentException("Expected USER role, got " + userMessage.role());
        }
        if (!interaction.sessionId().equals(sessionId)) {
            throw new IllegalArgumentException("Interaction does not belong to session");
        }
        Interaction updated = interaction.appendMessage(userMessage);
        return interactions.save(updated);
    }

    @Override
    public Interaction completeInteraction(Interaction interaction) {
        Interaction completed = interaction.complete();
        Interaction saved = interactions.save(completed);
        Session session = loadSession(saved.sessionId());
        events.publish(DomainEvent.of(EventType.INTERACTION_COMPLETED, session.agentId(),
                saved.sessionId(), java.util.Map.of("interactionId", saved.id().value())));
        return saved;
    }

    public PlatformConfiguration configuration() {
        return configuration;
    }
}
