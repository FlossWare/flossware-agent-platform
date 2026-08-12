package org.flossware.agent.platform.context;

import java.util.List;
import org.flossware.agent.domain.context.Context;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.memory.Memory;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.tool.ToolDefinition;

/**
 * Assembles a domain {@link Context} for an interaction turn.
 * Retrieval strategy (which memories, which tools) is a platform concern;
 * the resulting {@link Context} is the domain value object from flossware-agent.
 */
public interface ContextAssembler {
    Context assemble(Session session, Interaction interaction, List<Memory> memories,
                     List<ToolDefinition> tools);
}
