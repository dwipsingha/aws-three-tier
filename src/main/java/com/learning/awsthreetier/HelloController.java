
package com.learning.awsthreetier;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/api/hello")
    public Map<String, String> hello() {
        return Map.of(
            "message", "Hello! Welcome to my first AWS Three-Tier Java Application.",
            "application", "aws-three-tier",
            "status", "running"
        );
    }

    @GetMapping("/api/status")
    public Map<String, String> status() {
        return Map.of(
            "application", "aws-three-tier",
            "status", "UP",
            "environment", "local"
        );
    }
}
