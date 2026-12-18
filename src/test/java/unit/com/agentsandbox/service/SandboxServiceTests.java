package unit.com.agentsandbox.service;

import com.agentsandbox.service.SandboxService;
import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmd;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.command.ExecStartCmd;
import com.github.dockerjava.api.command.RemoveContainerCmd;
import com.github.dockerjava.api.command.StartContainerCmd;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.StreamType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SandboxServiceTests {

    private DockerClient dockerClient;
    private SandboxService service;

    @BeforeEach
    void setUp() {
        dockerClient = mock(DockerClient.class);
        service = new SandboxService(dockerClient);
    }

    @Test
    void createSandboxCreatesAndStartsUbuntuContainer() {
        CreateContainerCmd createCmd = mock(CreateContainerCmd.class);
        CreateContainerResponse response = new CreateContainerResponse();
        response.setId("container-123");
        StartContainerCmd startCmd = mock(StartContainerCmd.class);

        when(dockerClient.createContainerCmd("ubuntu:24.04")).thenReturn(createCmd);
        when(createCmd.withName(any())).thenReturn(createCmd);
        when(createCmd.withCmd("sleep", "infinity")).thenReturn(createCmd);
        when(createCmd.exec()).thenReturn(response);
        when(dockerClient.startContainerCmd("container-123")).thenReturn(startCmd);

        assertEquals("container-123", service.createSandbox());

        verify(createCmd).withName(org.mockito.ArgumentMatchers.matches("sandbox-.+"));
        verify(createCmd).withCmd("sleep", "infinity");
        verify(createCmd).exec();
        verify(dockerClient).startContainerCmd("container-123");
        verify(startCmd).exec();
    }

    @Test
    void executeCommandCollectsFramesFromDockerExec() {
        ExecCreateCmd execCreateCmd = mock(ExecCreateCmd.class);
        ExecCreateCmdResponse execResponse = mock(ExecCreateCmdResponse.class);
        ExecStartCmd execStartCmd = mock(ExecStartCmd.class);

        when(execResponse.getId()).thenReturn("exec-123");
        when(dockerClient.execCreateCmd("container-123")).thenReturn(execCreateCmd);
        when(execCreateCmd.withCmd("sh", "-c", "echo hello")).thenReturn(execCreateCmd);
        when(execCreateCmd.withAttachStdout(true)).thenReturn(execCreateCmd);
        when(execCreateCmd.withAttachStderr(true)).thenReturn(execCreateCmd);
        when(execCreateCmd.exec()).thenReturn(execResponse);
        when(dockerClient.execStartCmd("exec-123")).thenReturn(execStartCmd);
        when(execStartCmd.exec(any())).thenAnswer(invocation -> {
            ResultCallback.Adapter<Frame> callback = invocation.getArgument(0);
            callback.onNext(new Frame(StreamType.STDOUT, "hello".getBytes()));
            callback.onNext(new Frame(StreamType.STDOUT, "\n".getBytes()));
            callback.onComplete();
            return callback;
        });

        assertEquals("hello\n", service.executeCommand("container-123", "echo hello"));

        verify(execCreateCmd).withCmd("sh", "-c", "echo hello");
        verify(execCreateCmd).withAttachStdout(true);
        verify(execCreateCmd).withAttachStderr(true);
        verify(dockerClient).execStartCmd("exec-123");
    }

    @Test
    void destroySandboxForceRemovesContainer() {
        RemoveContainerCmd removeCmd = mock(RemoveContainerCmd.class);
        when(dockerClient.removeContainerCmd("container-123")).thenReturn(removeCmd);
        when(removeCmd.withForce(true)).thenReturn(removeCmd);

        service.destroySandbox("container-123");

        verify(removeCmd).withForce(true);
        verify(removeCmd).exec();
    }
}
