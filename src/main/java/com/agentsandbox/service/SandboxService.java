package com.agentsandbox.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SandboxService {

    private final DockerClient dockerClient;

    public SandboxService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

    public String createSandbox() {

        String sandboxName = "sandbox-" + UUID.randomUUID();

        CreateContainerResponse container =
                dockerClient.createContainerCmd("ubuntu:24.04")
                        .withName(sandboxName)
                        .withCmd("sleep", "3600")
                        .exec();

        dockerClient.startContainerCmd(container.getId()).exec();

        return container.getId();
    }
}