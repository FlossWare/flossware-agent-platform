package org.flossware.agent.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.flossware.agent.domain.agent.Agent;
import org.flossware.agent.domain.session.Session;
import org.flossware.agent.domain.session.SessionState;
import org.junit.jupiter.api.Test;

/** Confirms the platform module compiles and runs against released domain types. */
class DomainDependencyTest {

    @Test
    void canConstructAndTransitionDomainTypes() {
        Agent agent = Agent.create("x", "y");
        Session session = Session.create(agent.id()).activate();

        assertNotNull(agent.id());
        assertEquals(SessionState.ACTIVE, session.state());
        assertEquals(agent.id(), session.agentId());
    }
}
