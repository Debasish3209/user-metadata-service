package com.debasish.user_metadata_service.config;

import org.springframework.context.annotation.Configuration;

import io.micrometer.core.instrument.MeterRegistry;

@Configuration
public class MetricsConfig {

    public MetricsConfig(MeterRegistry registry) {
        registry.counter("total_requests");
        registry.counter("success_count");
        registry.counter("failure_count");
    }
}