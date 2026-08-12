package org.flossware.agent.platform.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.event.EventType;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.InteractionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.interaction.InteractionState;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.session.SessionState;
import org.flossware.agent.platform.support.InMemoryRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefaultAgentRuntimeTest {

    private InMemoryRepositories.Agents agents;
    private InMemoryRepositories.Sessions sessions;
    private InMemoryRepositories.Interactions interactions;
    private InMemoryRepositories.RecordingEvents events;
    private DefaultAgentRuntime runtime;

    @BeforeEach
    void setUp() {
        agents = new InMemoryRepositories.Agents();
        sessions = new InMemoryRepositories.Sessions();
        interactions = new InMemoryRepositories.Interactions();
        events = new InMemoryRepositories.RecordingEvents();
        runtime = new DefaultAgentRuntime(agents, sessions, interactions, events);
    }

    @Test
    void registerOpenBeginAppendCompletePersistsAndPublishesEvents() {
        Agent agent = runtime.registerAgent("coder", "writes code");
        assertEquals(agent, agents.findById(agent.id()).orElseThrow());

        Session session = runtime.openSession(agent.id());
        assertEquals(SessionState.ACTIVE, session.state());
        assertEquals(agent.id(), session.agentId());
        assertTrue(events.published().stream().anyMatch(e -> e.type() == EventType.SESSION_STARTED));

        Interaction interaction = runtime.beginInteraction(session.id());
        assertEquals(InteractionState.STARTED, interaction.state());
        assertEquals(session.id(), interaction.sessionId());

        Interaction withMsg = runtime.appendUserMessage(
                interaction.id(), Message.of(MessageRole.USER, "hello"));
        assertEquals(1, withMsg.messages().size());
        assertEquals(MessageRole.USER, withMsg.messages().get(0).role());
        assertEquals(withMsg, interactions.findById(withMsg.id()).orElseThrow());

        Interaction done = runtime.completeInteraction(withMsg.id());
        assertEquals(InteractionState.COMPLETED, done.state());
        assertTrue(events.published().stream().anyMatch(e -> e.type() == EventType.INTERACTION_COMPLETED));
        assertEquals(done, interactions.findById(done.id()).orElseThrow());
    }

    @Test
    void openSessionRejectsUnknownAgent() {
        assertThrows(IllegalArgumentException.class,
                () -> runtime.openSession(AgentId.of("missing")));
    }

    @Test
    void openSessionRejectsRetiredAgent() {
        Agent agent = runtime.registerAgent("a", "d");
        agents.save(agent.retire());
        assertThrows(IllegalStateException.class, () -> runtime.openSession(agent.id()));
    }

    @Test
    void beginInteractionRejectsClosedSession() {
        Agent agent = runtime.registerAgent("a", "d");
        Session session = runtime.openSession(agent.id());
        sessions.save(session.close());
        assertThrows(IllegalStateException.class, () -> runtime.beginInteraction(session.id()));
    }

    @Test
    void beginInteractionAllowsSuspendedSession() {
        Agent agent = runtime.registerAgent("a", "d");
        Session session = runtime.openSession(agent.id());
        Session suspended = sessions.save(session.suspend());
        Interaction interaction = runtime.beginInteraction(suspended.id());
        assertEquals(suspended.id(), interaction.sessionId());
    }

    @Test
    void appendRequiresUserRole() {
        Interaction interaction = openStartedInteraction();
        assertThrows(IllegalArgumentException.class,
                () -> runtime.appendUserMessage(
                        interaction.id(), Message.of(MessageRole.ASSISTANT, "nope")));
    }

    @Test
    void appendRejectsUnknownInteraction() {
        assertThrows(IllegalArgumentException.class,
                () -> runtime.appendUserMessage(
                        InteractionId.of("missing"), Message.of(MessageRole.USER, "hi")));
    }

    @Test
    void appendRejectsTerminalInteraction() {
        Interaction interaction = openStartedInteraction();
        runtime.completeInteraction(interaction.id());
        assertThrows(IllegalStateException.class,
                () -> runtime.appendUserMessage(
                        interaction.id(), Message.of(MessageRole.USER, "late")));
    }

    @Test
    void completeRejectsUnknownInteraction() {
        assertThrows(IllegalArgumentException.class,
                () -> runtime.completeInteraction(InteractionId.of("missing")));
    }

    @Test
    void completeRejectsWhenOwningSessionMissing() {
        Interaction interaction = openStartedInteraction();
        sessions.delete(interaction.sessionId());
        assertThrows(IllegalStateException.class,
                () -> runtime.completeInteraction(interaction.id()));
    }

    @Test
    void completeIsIdempotentFailureOnAlreadyCompleted() {
        Interaction interaction = openStartedInteraction();
        runtime.completeInteraction(interaction.id());
        assertThrows(IllegalStateException.class,
                () -> runtime.completeInteraction(interaction.id()));
    }

    @Test
    void interactionIsOwnedBySessionInRepository() {
        Interaction interaction = openStartedInteraction();
        assertEquals(1, interactions.findBySessionId(interaction.sessionId()).size());
        assertEquals(interaction.id(),
                interactions.findBySessionId(interaction.sessionId()).get(0).id());
    }

    private Interaction openStartedInteraction() {
        Agent agent = runtime.registerAgent("a", "d");
        Session session = runtime.openSession(agent.id());
        return runtime.beginInteraction(session.id());
    }
}
