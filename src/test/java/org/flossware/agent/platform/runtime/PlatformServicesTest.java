package org.flossware.agent.platform.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
                .eventPublisher(new InMemoryRepositories.RecordingEvents())
                .build();
    }

    @Test
    void builderRequiresFoundationPortsAndExposesRuntime() {
        PlatformServices s = services();
        assertNotNull(s.agentRuntime());
        assertNotNull(s.contextAssembler());
        assertNotNull(s.agentRepository());
        assertNotNull(s.sessionRepository());
        assertNotNull(s.interactionRepository());
        assertNotNull(s.eventPublisher());
    }

    @Test
    void builderRejectsMissingPort() {
        assertThrows(NullPointerException.class, () -> PlatformServices.builder().build());
    }

    @Test
    void runtimeRoundTripUsesInjectedRepositories() {
        PlatformServices s = services();
        Agent agent = s.agentRuntime().registerAgent("a", "d");
        Session session = s.agentRuntime().openSession(agent.id());
        Interaction interaction = s.agentRuntime().beginInteraction(session.id());
        interaction = s.agentRuntime().appendUserMessage(
                interaction.id(), Message.of(MessageRole.USER, "hi"));

        assertEquals(1, s.interactionRepository().findBySessionId(session.id()).size());
        assertEquals("hi",
                s.interactionRepository().findById(interaction.id()).orElseThrow()
                        .messages().get(0).content());
    }

    @Test
    void contextAssemblerBuildsContextFromSessionAndInteraction() {
        PlatformServices s = services();
        Agent agent = s.agentRuntime().registerAgent("a", "d");
        Session session = s.agentRuntime().openSession(agent.id());
        Interaction interaction = s.agentRuntime().beginInteraction(session.id());
        interaction = s.agentRuntime().appendUserMessage(
                interaction.id(), Message.of(MessageRole.USER, "hi"));

        Context ctx = s.contextAssembler().assemble(session, interaction, List.of(), List.of());
        assertEquals(1, ctx.messages().size());
        assertEquals(session.id().value(), ctx.attributes().get("sessionId"));
    }
}
