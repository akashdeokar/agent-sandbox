package unit.com.agentsandbox.controller;

import com.agentsandbox.controller.SandboxController;
import com.agentsandbox.service.SandboxService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SandboxControllerTests {

    private SandboxService sandboxService;
    private SandboxController controller;

    @BeforeEach
    void setUp() {
        sandboxService = mock(SandboxService.class);
        controller = new SandboxController(sandboxService);
    }

    @Test
    void createSandboxDelegatesToService() {
        when(sandboxService.createSandbox()).thenReturn("container-123");

        assertEquals("container-123", controller.createSandbox());
        verify(sandboxService).createSandbox();
    }

    @Test
    void executeCommandDelegatesPathAndCommandToService() {
        when(sandboxService.executeCommand("container-123", "echo hello"))
                .thenReturn("hello\n");

        assertEquals("hello\n",
                controller.executeCommand("container-123", "echo hello"));
        verify(sandboxService).executeCommand("container-123", "echo hello");
    }

    @Test
    void destroySandboxDelegatesIdToService() {
        controller.destroySandbox("container-123");

        verify(sandboxService).destroySandbox("container-123");
    }
}
