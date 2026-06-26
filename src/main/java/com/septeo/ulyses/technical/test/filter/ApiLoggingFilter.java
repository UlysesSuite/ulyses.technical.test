package com.septeo.ulyses.technical.test.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class ApiLoggingFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String method = request.getMethod();
        String url = request.getRequestURI();
        LocalDateTime dateTime = LocalDateTime.now();
        filterChain.doFilter(request, response);
        long duration = System.currentTimeMillis() - start;
        int status = response.getStatus();
        String log = String.format("[%s] %s %s | Status: %d | Time: %d ms", dateTime, method, url, status, duration);
        java.nio.file.Files.writeString(
                java.nio.file.Path.of("septeo-ulyses-log.txt"), log + System.lineSeparator(),
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND
        );
    }
}
