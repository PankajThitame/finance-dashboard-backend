package com.example.finance.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Interceptor that enforces API rate limiting using the Bucket4j library.
 * Prevents DDoS and brute-force attacks by limiting requests per IP address.
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    // Store buckets per IP address
    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    // Create a bucket: 50 requests per minute per IP to protect the API
    private Bucket createNewBucket() {
        Bandwidth limit = Bandwidth.classic(50, Refill.greedy(50, Duration.ofMinutes(1)));
        return Bucket.builder().addLimit(limit).build();
    }

    private Bucket resolveBucket(String ip) {
        return cache.computeIfAbsent(ip, k -> createNewBucket());
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        // Exclude Swagger UI from rate limiting
        if (request.getRequestURI().startsWith("/swagger-ui") || request.getRequestURI().startsWith("/api-docs")) {
            return true;
        }

        String ip = request.getRemoteAddr();
        Bucket bucket = resolveBucket(ip);

        // Try to consume a token
        if (bucket.tryConsume(1)) {
            return true;
        }

        // Exhausted
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.getWriter().write("Too many requests! Rate limit exceeded. Please wait before trying again.");
        return false;
    }
}
