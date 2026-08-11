package org.flossware.agent.platform.runtime;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.context.Context;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.platform.config.PlatformConfiguration;
import org.flossware.agent.platform.support.InMemoryRepositories;
import org.junit.jupiter.api.Test;

class PlatformServicesTest {

    private PlatformServices services() {
        return PlatformServices.builder()
                .configuration(PlatformConfiguration.defaults())
                .agentRepository(new InMemoryRepositories.Agents())
                .sessionRepository(new InMemoryRepositories.Sessions())
                .interactionRepository(new InMemoryRepositories.Interactions())
                .memoryRepository(new InMemoryRepositories.Memories())
                .taskRepository(new InMemoryRepositories.Tasks())
                .artifactRepository(new InMemoryRepositories.Artifacts())
                .modelProvider(new InMemoryRepositories.StubModel())
                .toolExecutor(new InMemoryRepositories.StubTools())
                .eventPublisher(new InMemoryRepositories.RecordingEvents())
                .build();
    }

    @Test
    void builderRequiresPortsAndExposesRuntime() {
        PlatformServices s = services();
        assertNotNull(s.agentRuntime());
        assertNotNull(s.contextAssembler());
        assertNotNull(s.modelProvider());
        assertEquals("stub", s.modelProvider().providerId().value());
    }

    @Test
    void builderRejectsMissingPort() {
        assertThrows(NullPointerException.class, () -> PlatformServices.builder().build());
    }

    @Test
    void platformConsumesDomainContextWithoutDuplication() {
        PlatformServices s = services();
        Agent agent = s.agentRuntime().registerAgent("a", "d");
        Session session = s.agentRuntime().openSession(agent.id());
        Interaction interaction = s.agentRuntime().beginInteraction(session.id());
        interaction = s.agentRuntime().appendUserMessage(session.id(), interaction,
                Message.of(MessageRole.USER, "hi"));

        Context ctx = s.contextAssembler().assemble(session, interaction, List.of(), List.of());
        assertEquals(1, ctx.messages().size());
        assertEquals(session.id().value(), ctx.attributes().get("sessionId"));
        assertEquals("org.flossware.agent.domain.context.Context", ctx.getClass().getName());
    }

    @Test
    void componentsConstructIndependently() {
        var agents = new InMemoryRepositories.Agents();
        var sessions = new InMemoryRepositories.Sessions();
        var interactions = new InMemoryRepositories.Interactions();
        var events = new InMemoryRepositories.RecordingEvents();
        DefaultAgentRuntime runtime = new DefaultAgentRuntime(
                PlatformConfiguration.defaults(), agents, sessions, interactions, events);
        assertDoesNotThrow(() -> runtime.registerAgent("solo", "independent"));
    }
}
