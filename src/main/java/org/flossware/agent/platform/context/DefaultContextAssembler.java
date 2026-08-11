package org.flossware.agent.platform.context;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.flossware.agent.domain.context.Context;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.memory.Memory;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.tool.ToolDefinition;

/**
 * Baseline assembler: interaction messages + provided memories and tools.
 * No ranking, truncation, or vector search — those belong in later adapters.
 */
public final class DefaultContextAssembler implements ContextAssembler {
    @Override
    public Context assemble(Session session, Interaction interaction, List<Memory> memories,
                            List<ToolDefinition> tools) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(interaction, "interaction");
        return Context.of(
                interaction.messages(),
                memories == null ? List.of() : List.copyOf(memories),
                tools == null ? List.of() : List.copyOf(tools),
                Map.of("sessionId", session.id().value()));
    }
}
