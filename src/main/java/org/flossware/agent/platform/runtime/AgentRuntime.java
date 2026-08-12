package org.flossware.agent.platform.runtime;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.InteractionId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.session.Session;

/**
 * Minimal orchestration boundary for durable session/interaction work.
 * Implementations coordinate domain ports without embedding infrastructure.
 * A full model/tool execution loop is intentionally not part of this interface yet.
 */
public interface AgentRuntime {

    /** Creates an agent definition and persists it. */
    Agent registerAgent(String name, String description);

    /** Opens a new session for an existing usable agent and activates it. */
    Session openSession(AgentId agentId);

    /** Loads a session by id; does not change state. */
    Session loadSession(SessionId sessionId);

    /** Starts a new interaction on a resumable session. */
    Interaction beginInteraction(SessionId sessionId);

    /**
     * Loads the interaction, appends a user message, and persists the result.
     * Does not invoke a model provider.
     */
    Interaction appendUserMessage(InteractionId interactionId, Message userMessage);

    /**
     * Loads the interaction, completes it via domain lifecycle rules, and persists it.
     * Validates that the owning session still exists.
     */
    Interaction completeInteraction(InteractionId interactionId);
}
