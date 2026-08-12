package org.flossware.agent.platform.runtime;

import java.util.Objects;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.SessionRepository;
import org.flossware.agent.platform.config.PlatformConfiguration;
import org.flossware.agent.platform.context.ContextAssembler;
import org.flossware.agent.platform.context.DefaultContextAssembler;

/**
 * Composition root for the foundation runtime.
 * Only ports required by implemented behavior are mandatory; additional ports
 * (memory, model, tools, artifacts) are added when those capabilities land.
 */
public final class PlatformServices {

    private final PlatformConfiguration configuration;
    private final AgentRepository agentRepository;
    private final SessionRepository sessionRepository;
    private final InteractionRepository interactionRepository;
    private final EventPublisher eventPublisher;
    private final ContextAssembler contextAssembler;
    private final AgentRuntime agentRuntime;

    private PlatformServices(Builder b) {
        this.configuration = Objects.requireNonNull(b.configuration, "configuration");
        this.agentRepository = Objects.requireNonNull(b.agentRepository, "agentRepository");
        this.sessionRepository = Objects.requireNonNull(b.sessionRepository, "sessionRepository");
        this.interactionRepository = Objects.requireNonNull(b.interactionRepository, "interactionRepository");
        this.eventPublisher = Objects.requireNonNull(b.eventPublisher, "eventPublisher");
        this.contextAssembler = b.contextAssembler != null
                ? b.contextAssembler
                : new DefaultContextAssembler();
        this.agentRuntime = b.agentRuntime != null
                ? b.agentRuntime
                : new DefaultAgentRuntime(agentRepository, sessionRepository,
                        interactionRepository, eventPublisher);
    }

    public static Builder builder() {
        return new Builder();
    }

    public PlatformConfiguration configuration() {
        return configuration;
    }

    public AgentRepository agentRepository() {
        return agentRepository;
    }

    public SessionRepository sessionRepository() {
        return sessionRepository;
    }

    public InteractionRepository interactionRepository() {
        return interactionRepository;
    }

    public EventPublisher eventPublisher() {
        return eventPublisher;
    }

    public ContextAssembler contextAssembler() {
        return contextAssembler;
    }

    public AgentRuntime agentRuntime() {
        return agentRuntime;
    }

    public static final class Builder {
        private PlatformConfiguration configuration = PlatformConfiguration.defaults();
        private AgentRepository agentRepository;
        private SessionRepository sessionRepository;
        private InteractionRepository interactionRepository;
        private EventPublisher eventPublisher;
        private ContextAssembler contextAssembler;
        private AgentRuntime agentRuntime;

        public Builder configuration(PlatformConfiguration c) {
            this.configuration = c;
            return this;
        }

        public Builder agentRepository(AgentRepository r) {
            this.agentRepository = r;
            return this;
        }

        public Builder sessionRepository(SessionRepository r) {
            this.sessionRepository = r;
            return this;
        }

        public Builder interactionRepository(InteractionRepository r) {
            this.interactionRepository = r;
            return this;
        }

        public Builder eventPublisher(EventPublisher p) {
            this.eventPublisher = p;
            return this;
        }

        public Builder contextAssembler(ContextAssembler a) {
            this.contextAssembler = a;
            return this;
        }

        public Builder agentRuntime(AgentRuntime r) {
            this.agentRuntime = r;
            return this;
        }

        public PlatformServices build() {
            return new PlatformServices(this);
        }
    }
}
