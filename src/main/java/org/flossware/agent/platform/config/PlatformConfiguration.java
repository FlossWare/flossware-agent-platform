package org.flossware.agent.platform.config;

/**
 * Infrastructure-neutral platform settings for the foundation runtime.
 *
 * <p>Deployment-specific values (JDBC URLs, API keys, hostnames, provider credentials)
 * must not be placed here; they belong in adapter or deployment configuration when those
 * capabilities are implemented.
 *
 * <p>This type intentionally has no free-form attribute bag. Typed fields are added only
 * when implemented behavior needs them.
 */
public final class PlatformConfiguration {

    private static final PlatformConfiguration DEFAULTS = new PlatformConfiguration();

    private PlatformConfiguration() {
    }

    public static PlatformConfiguration defaults() {
        return DEFAULTS;
    }
}
