package org.flossware.agent.platform.context;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.context.Context;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.message.MessageRole;
import org.flossware.agent.domain.session.Session;
import org.junit.jupiter.api.Test;

class DefaultContextAssemblerTest {

    private final DefaultContextAssembler assembler = new DefaultContextAssembler();

    @Test
    void assembleIncludesMessagesAndSessionAttribute() {
        Agent agent = Agent.create("a", "d");
        Session session = Session.create(agent.id()).activate();
        Interaction interaction = Interaction.start(session.id())
                .appendMessage(Message.of(MessageRole.USER, "hello"));

        Context ctx = assembler.assemble(session, interaction, List.of(), List.of());

        assertEquals(1, ctx.messages().size());
        assertEquals("hello", ctx.messages().get(0).content());
        assertEquals(session.id().value(), ctx.attributes().get("sessionId"));
        assertTrue(ctx.memories().isEmpty());
        assertTrue(ctx.tools().isEmpty());
    }

    @Test
    void assembleRejectsNullSessionOrInteraction() {
        Agent agent = Agent.create("a", "d");
        Session session = Session.create(agent.id()).activate();
        Interaction interaction = Interaction.start(session.id());

        assertThrows(NullPointerException.class,
                () -> assembler.assemble(null, interaction, List.of(), List.of()));
        assertThrows(NullPointerException.class,
                () -> assembler.assemble(session, null, List.of(), List.of()));
    }
}
