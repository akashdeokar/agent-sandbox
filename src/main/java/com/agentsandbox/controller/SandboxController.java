package com.agentsandbox.controller;

import com.agentsandbox.service.SandboxService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
public class SandboxController {

    private final SandboxService sandboxService;

    public SandboxController(SandboxService sandboxService) {
        this.sandboxService = sandboxService;
    }

    @PostMapping("/sandboxes")
    public String createSandbox() {
        return sandboxService.createSandbox();
    }

    @PostMapping("/sandboxes/{id}/execute")
    public String executeCommand(@PathVariable String id, @RequestParam String command) {
        return sandboxService.executeCommand(id, command);
    }

    @DeleteMapping("/sandboxes/{id}")
    public void destroySandbox(@PathVariable String id) {
        sandboxService.destroySandbox(id);
    }
}