package com.agentsandbox.controller;

import com.agentsandbox.service.SandboxService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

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
}