package org.flossware.agent.platform.config;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.flossware.agent.domain.id.Identifiers.ModelId;

/**
 * Minimal, infrastructure-neutral platform settings.
 * Concrete adapter configuration (JDBC URLs, API keys, MCP hosts) belongs in
 * deployment configuration, not here.
 */
public final class PlatformConfiguration {
    private final ModelId defaultModelId;
    private final Map<String, String> attributes;

    private PlatformConfiguration(ModelId defaultModelId, Map<String, String> attributes) {
        this.defaultModelId = defaultModelId;
        this.attributes = Collections.unmodifiableMap(Objects.requireNonNull(attributes, "attributes"));
    }

    public static PlatformConfiguration defaults() {
        return new PlatformConfiguration(null, Map.of());
    }

    public static PlatformConfiguration of(ModelId defaultModelId, Map<String, String> attributes) {
        return new PlatformConfiguration(defaultModelId, Map.copyOf(attributes));
    }

    public Optional<ModelId> defaultModelId() {
        return Optional.ofNullable(defaultModelId);
    }

    public Map<String, String> attributes() {
        return attributes;
    }
}
