package com.agentsandbox.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTests {

    @Test
    void healthReturnsRunningStatus() {
        HealthController controller = new HealthController();

        assertEquals("Agent Sandbox is running", controller.health());
    }
}
