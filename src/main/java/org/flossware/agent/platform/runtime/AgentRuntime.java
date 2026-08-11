package org.flossware.agent.platform.runtime;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.id.Identifiers.AgentId;
import org.flossware.agent.domain.id.Identifiers.SessionId;
import org.flossware.agent.domain.interaction.Interaction;
import org.flossware.agent.domain.message.Message;
import org.flossware.agent.domain.session.Session;

/**
 * Minimal orchestration boundary for durable session/interaction work.
 * Implementations coordinate domain ports without embedding infrastructure.
 * A full model/tool execution loop is intentionally not required of this interface yet.
 */
public interface AgentRuntime {
    /** Creates an agent definition and persists it. */
    Agent registerAgent(String name, String description);

    /** Opens a new session for an existing agent and activates it. */
    Session openSession(AgentId agentId);

    /** Loads a session by id; does not change state. */
    Session loadSession(SessionId sessionId);

    /** Starts a new interaction on a resumable session. */
    Interaction beginInteraction(SessionId sessionId);

    /**
     * Appends a user message to a started interaction and persists the interaction.
     * Does not invoke a model provider; that belongs to a later turn-execution API.
     */
    Interaction appendUserMessage(SessionId sessionId, Interaction interaction, Message userMessage);

    /** Completes an interaction and persists the result. */
    Interaction completeInteraction(Interaction interaction);
}
