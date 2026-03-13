package com.uqai.banking.api.controller;

import java.time.OffsetDateTime;
import java.util.Map;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check endpoint for liveness and readiness monitoring.
 *
 * @author Luis Cutiopala
 * @since 2026-01-01
 */
@Tag(name = "Health")
@RestController
@RequestMapping("/api/health")
public class HealthController {

/**
 * Returns the current health status of the service.
 *
 * @return a map containing status, service name, and current timestamp
 */
@GetMapping
public Map<String, Object> health() {
return Map.of(
"status", "UP",
"service", "banking",
"timestamp", OffsetDateTime.now());
}
}
