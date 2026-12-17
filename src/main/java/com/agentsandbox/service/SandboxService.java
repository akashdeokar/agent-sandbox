package com.agentsandbox.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import org.springframework.stereotype.Service;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.model.Frame;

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
                        .withCmd("sleep", "infinity")
                        .exec();

        dockerClient.startContainerCmd(container.getId()).exec();

        return container.getId();
    }

    public String executeCommand(String containerId, String command) {

        var execCreate = dockerClient.execCreateCmd(containerId)
                .withCmd("sh", "-c", command)
                .withAttachStdout(true)
                .withAttachStderr(true)
                .exec();

        var output = new StringBuilder();

        try {
            dockerClient.execStartCmd(execCreate.getId())
                    .exec(new ResultCallback.Adapter<Frame>() {
                        @Override
                        public void onNext(Frame frame) {
                            output.append(new String(frame.getPayload()));
                        }
                    })
                    .awaitCompletion();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // sets the interrupted flag as true so that code above can know the thread was interrupted
            throw new RuntimeException(e);
        }

        return output.toString();
    }

    public void destroySandbox(String containerId) {
        dockerClient.removeContainerCmd(containerId)
                .withForce(true)
                .exec();
    }
}