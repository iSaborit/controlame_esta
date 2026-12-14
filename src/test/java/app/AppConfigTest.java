package app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.After;
import org.junit.Test;

public class AppConfigTest {
    @After
    public void clearProps() {
        System.clearProperty("mock");
        System.clearProperty("port");
    }

    @Test
    public void defaultsWithoutMockUsesPort5000() {
        System.clearProperty("mock");
        System.clearProperty("port");
        AppConfig config = AppConfig.defaults();
        assertNull(config.getMockMode());
        assertEquals(5000, config.getPort());
    }

    @Test
    public void defaultsWithMockAliceUsesPort5100() {
        System.setProperty("mock", "alice");
        AppConfig config = AppConfig.defaults();
        assertEquals("alice", config.getMockMode());
        assertEquals(5100, config.getPort());
    }

    @Test
    public void defaultsWithMockBobUsesPort5101() {
        System.setProperty("mock", "BOB");
        AppConfig config = AppConfig.defaults();
        assertEquals("bob", config.getMockMode());
        assertEquals(5101, config.getPort());
    }

    @Test
    public void explicitPortOverridesMockDefaultPort() {
        System.setProperty("mock", "alice");
        System.setProperty("port", "5200");
        AppConfig config = AppConfig.defaults();
        assertEquals("alice", config.getMockMode());
        assertEquals(5200, config.getPort());
    }
}
