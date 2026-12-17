package com.agentsandbox.docker;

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
