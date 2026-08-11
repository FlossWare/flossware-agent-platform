package org.flossware.agent.platform;

import static org.junit.jupiter.api.Assertions.*;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.session.SessionState;
import org.junit.jupiter.api.Test;

/** Proves the platform module depends on and uses flossware-agent types. */
class DomainDependencyTest {
    @Test
    void domainTypesAreFromFlosswareAgentPackage() {
        Agent agent = Agent.create("x", "y");
        Session session = Session.create(agent.id()).activate();
        assertTrue(agent.getClass().getName().startsWith("org.flossware.agent.domain."));
        assertTrue(session.getClass().getName().startsWith("org.flossware.agent.domain."));
        assertEquals(SessionState.ACTIVE, session.state());
    }

    @Test
    void platformDoesNotDefineParallelAgentType() throws ClassNotFoundException {
        Class.forName("org.flossware.agent.domain.agent.Agent");
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("org.flossware.agent.platform.domain.Agent"));
    }
}
