package com.qr.demo;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {

	@GetMapping("/health")
	ResponseEntity<Map<String, Object>> health() {
		Map<String, Object> body = Map.of(
			"status", "UP",
			"timestamp", Instant.now().toString()
		);
		return ResponseEntity.ok(body);
	}
}
