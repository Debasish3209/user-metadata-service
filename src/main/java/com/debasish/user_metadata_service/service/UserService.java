package com.debasish.user_metadata_service.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import com.debasish.user_metadata_service.dto.UserRequest;
import com.debasish.user_metadata_service.entity.User;
import com.debasish.user_metadata_service.repository.UserRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.micrometer.core.instrument.MeterRegistry;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    public User createUser(UserRequest request) {

        long start = System.currentTimeMillis();
        meterRegistry.counter("total_requests").increment();

        try {
            // Idempotency check
            Optional<User> existing = userRepository.findByEmail(request.getEmail());
            if (existing.isPresent()) {
                log.info("User already exists for email={}", request.getEmail());
                meterRegistry.counter("success_count").increment();
                return existing.get();
            }

            User user = User.builder()
                    .userId(request.getUserId())
                    .name(request.getName())
                    .email(request.getEmail())
                    .phone(request.getPhone())
                    .createdAt(LocalDateTime.now())
                    .build();

            User savedUser = saveWithRetry(user);

            meterRegistry.counter("success_count").increment();
            return savedUser;

        } catch (Exception e) {
            meterRegistry.counter("failure_count").increment();

            log.error("Error creating user email={} error={}",
                    request.getEmail(),
                    e.getMessage());

            throw e;

        } finally {
            long latency = System.currentTimeMillis() - start;

            meterRegistry.timer("request_latency_ms")
                    .record(latency, TimeUnit.MILLISECONDS);
        }
    }

    @Retry(name = "userRetry", fallbackMethod = "fallbackSave")
    @CircuitBreaker(name = "userCB", fallbackMethod = "fallbackSave")
    public User saveWithRetry(User user) {
        return userRepository.save(user);
    }

    public User fallbackSave(User user, Throwable t) {
        log.error("Fallback triggered for userId={} error={}",
                user.getUserId(),
                t.getMessage());

        throw new RuntimeException("Database failure after retries and circuit breaker", t);
    }

    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }
}