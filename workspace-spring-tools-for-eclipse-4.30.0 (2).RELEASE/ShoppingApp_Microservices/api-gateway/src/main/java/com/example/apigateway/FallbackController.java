package com.example.apigateway;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {
//	default response when a downstream service fails or the circuit breaker is open, preventing errors from reaching the client.
    @GetMapping("/fallback")
    public String fallback() {
        return "Service is down. Please try again later.";
    }
}
