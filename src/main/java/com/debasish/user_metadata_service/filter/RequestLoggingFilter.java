package com.debasish.user_metadata_service.filter;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RequestLoggingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;

        String requestId = UUID.randomUUID().toString();
        long start = System.currentTimeMillis();

        MDC.put("requestId", requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            long latency = System.currentTimeMillis() - start;

            log.info("RequestId={} Method={} URI={} Latency={}ms",
                    requestId,
                    req.getMethod(),
                    req.getRequestURI(),
                    latency);

            MDC.clear();
        }
    }
}