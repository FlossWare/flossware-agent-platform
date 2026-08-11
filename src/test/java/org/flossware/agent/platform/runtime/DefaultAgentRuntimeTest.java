package org.flossware.agent.platform.runtime;

import static org.junit.jupiter.api.Assertions.*;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.event.EventType;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.interaction.InteractionState;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.session.SessionState;
import org.flossware.agent.platform.config.PlatformConfiguration;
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
        runtime = new DefaultAgentRuntime(
                PlatformConfiguration.defaults(), agents, sessions, interactions, events);
    }

    @Test
    void registerOpenSessionBeginAppendCompleteUsesDomainTypes() {
        Agent agent = runtime.registerAgent("coder", "writes code");
        assertNotNull(agent.id());
        assertEquals(agent, agents.findById(agent.id()).orElseThrow());

        Session session = runtime.openSession(agent.id());
        assertEquals(SessionState.ACTIVE, session.state());
        assertEquals(agent.id(), session.agentId());
        assertTrue(events.published().stream()
                .anyMatch(e -> e.type() == EventType.SESSION_STARTED));

        Interaction interaction = runtime.beginInteraction(session.id());
        assertEquals(InteractionState.STARTED, interaction.state());

        Message user = Message.of(MessageRole.USER, "hello");
        Interaction withMsg = runtime.appendUserMessage(session.id(), interaction, user);
        assertEquals(1, withMsg.messages().size());
        assertEquals(MessageRole.USER, withMsg.messages().get(0).role());

        Interaction done = runtime.completeInteraction(withMsg);
        assertEquals(InteractionState.COMPLETED, done.state());
        assertTrue(events.published().stream()
                .anyMatch(e -> e.type() == EventType.INTERACTION_COMPLETED));

        assertEquals(done, interactions.findById(done.id()).orElseThrow());
    }

    @Test
    void openSessionRejectsUnknownAgent() {
        assertThrows(IllegalArgumentException.class,
                () -> runtime.openSession(org.flossware.agent.domain.id.Identifiers.AgentId.of("missing")));
    }

    @Test
    void beginInteractionRejectsClosedSession() {
        Agent agent = runtime.registerAgent("a", "d");
        Session session = runtime.openSession(agent.id());
        Session closed = sessions.save(session.close());
        assertThrows(IllegalStateException.class, () -> runtime.beginInteraction(closed.id()));
    }

    @Test
    void appendRequiresUserRole() {
        Agent agent = runtime.registerAgent("a", "d");
        Session session = runtime.openSession(agent.id());
        Interaction interaction = runtime.beginInteraction(session.id());
        Message assistant = Message.of(MessageRole.ASSISTANT, "nope");
        assertThrows(IllegalArgumentException.class,
                () -> runtime.appendUserMessage(session.id(), interaction, assistant));
    }

    @Test
    void lifecycleTransitionsRemainDomainDriven() {
        Agent agent = runtime.registerAgent("a", "d");
        Session active = runtime.openSession(agent.id());
        Session suspended = active.suspend();
        assertNotSame(active, suspended);
        assertEquals(SessionState.ACTIVE, active.state());
        assertEquals(SessionState.SUSPENDED, suspended.state());
        sessions.save(suspended);
        Interaction interaction = runtime.beginInteraction(suspended.id());
        assertEquals(suspended.id(), interaction.sessionId());
    }
}
