package unit.com.agentsandbox.docker;

import com.agentsandbox.docker.DockerConfig;
import com.github.dockerjava.api.DockerClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class DockerConfigTests {

    @Test
    void dockerClientCreatesConfiguredClient() {
        DockerClient dockerClient = new DockerConfig().dockerClient();

        assertNotNull(dockerClient);
    }
}
