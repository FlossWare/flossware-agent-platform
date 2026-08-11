package org.flossware.agent.platform.runtime;

import java.util.Objects;
import org.flossware.agent.port.AgentRepository;
import org.flossware.agent.port.ArtifactRepository;
import org.flossware.agent.port.EventPublisher;
import org.flossware.agent.port.InteractionRepository;
import org.flossware.agent.port.MemoryRepository;
import org.flossware.agent.port.ModelProvider;
import org.flossware.agent.port.SessionRepository;
import org.flossware.agent.port.TaskRepository;
import org.flossware.agent.port.ToolExecutor;
import org.flossware.agent.platform.config.PlatformConfiguration;
import org.flossware.agent.platform.context.ContextAssembler;
import org.flossware.agent.platform.context.DefaultContextAssembler;

/**
 * Composition root holding domain ports and platform components.
 * Adapters (persistence, model providers, tools, events) are injected;
 * this class does not construct infrastructure.
 */
public final class PlatformServices {
    private final PlatformConfiguration configuration;
    private final AgentRepository agentRepository;
    private final SessionRepository sessionRepository;
    private final InteractionRepository interactionRepository;
    private final MemoryRepository memoryRepository;
    private final TaskRepository taskRepository;
    private final ArtifactRepository artifactRepository;
    private final ModelProvider modelProvider;
    private final ToolExecutor toolExecutor;
    private final EventPublisher eventPublisher;
    private final ContextAssembler contextAssembler;
    private final AgentRuntime agentRuntime;

    private PlatformServices(Builder b) {
        this.configuration = Objects.requireNonNull(b.configuration, "configuration");
        this.agentRepository = Objects.requireNonNull(b.agentRepository, "agentRepository");
        this.sessionRepository = Objects.requireNonNull(b.sessionRepository, "sessionRepository");
        this.interactionRepository = Objects.requireNonNull(b.interactionRepository, "interactionRepository");
        this.memoryRepository = Objects.requireNonNull(b.memoryRepository, "memoryRepository");
        this.taskRepository = Objects.requireNonNull(b.taskRepository, "taskRepository");
        this.artifactRepository = Objects.requireNonNull(b.artifactRepository, "artifactRepository");
        this.modelProvider = Objects.requireNonNull(b.modelProvider, "modelProvider");
        this.toolExecutor = Objects.requireNonNull(b.toolExecutor, "toolExecutor");
        this.eventPublisher = Objects.requireNonNull(b.eventPublisher, "eventPublisher");
        this.contextAssembler = b.contextAssembler != null
                ? b.contextAssembler
                : new DefaultContextAssembler();
        this.agentRuntime = b.agentRuntime != null
                ? b.agentRuntime
                : new DefaultAgentRuntime(configuration, agentRepository, sessionRepository,
                        interactionRepository, eventPublisher);
    }

    public static Builder builder() {
        return new Builder();
    }

    public PlatformConfiguration configuration() { return configuration; }
    public AgentRepository agentRepository() { return agentRepository; }
    public SessionRepository sessionRepository() { return sessionRepository; }
    public InteractionRepository interactionRepository() { return interactionRepository; }
    public MemoryRepository memoryRepository() { return memoryRepository; }
    public TaskRepository taskRepository() { return taskRepository; }
    public ArtifactRepository artifactRepository() { return artifactRepository; }
    public ModelProvider modelProvider() { return modelProvider; }
    public ToolExecutor toolExecutor() { return toolExecutor; }
    public EventPublisher eventPublisher() { return eventPublisher; }
    public ContextAssembler contextAssembler() { return contextAssembler; }
    public AgentRuntime agentRuntime() { return agentRuntime; }

    public static final class Builder {
        private PlatformConfiguration configuration = PlatformConfiguration.defaults();
        private AgentRepository agentRepository;
        private SessionRepository sessionRepository;
        private InteractionRepository interactionRepository;
        private MemoryRepository memoryRepository;
        private TaskRepository taskRepository;
        private ArtifactRepository artifactRepository;
        private ModelProvider modelProvider;
        private ToolExecutor toolExecutor;
        private EventPublisher eventPublisher;
        private ContextAssembler contextAssembler;
        private AgentRuntime agentRuntime;

        public Builder configuration(PlatformConfiguration c) { this.configuration = c; return this; }
        public Builder agentRepository(AgentRepository r) { this.agentRepository = r; return this; }
        public Builder sessionRepository(SessionRepository r) { this.sessionRepository = r; return this; }
        public Builder interactionRepository(InteractionRepository r) { this.interactionRepository = r; return this; }
        public Builder memoryRepository(MemoryRepository r) { this.memoryRepository = r; return this; }
        public Builder taskRepository(TaskRepository r) { this.taskRepository = r; return this; }
        public Builder artifactRepository(ArtifactRepository r) { this.artifactRepository = r; return this; }
        public Builder modelProvider(ModelProvider p) { this.modelProvider = p; return this; }
        public Builder toolExecutor(ToolExecutor e) { this.toolExecutor = e; return this; }
        public Builder eventPublisher(EventPublisher p) { this.eventPublisher = p; return this; }
        public Builder contextAssembler(ContextAssembler a) { this.contextAssembler = a; return this; }
        public Builder agentRuntime(AgentRuntime r) { this.agentRuntime = r; return this; }

        public PlatformServices build() {
            return new PlatformServices(this);
        }
    }
}
