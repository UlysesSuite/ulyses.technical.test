package com.septeo.ulyses.technical.test.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class RequestResponseLoggingInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger("api-logger");
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private static final String REQUEST_START_TIME = "requestStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Record start time
        request.setAttribute(REQUEST_START_TIME, System.currentTimeMillis());

        // Log request details
        logger.info("REQUEST: [{}] {} {} started",
                LocalDateTime.now().format(formatter),
                request.getMethod(),
                request.getRequestURI());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // Calculate processing time
        Long startTime = (Long) request.getAttribute(REQUEST_START_TIME);
        long processingTime = System.currentTimeMillis() - startTime;

        // Log response details
        logger.info("RESPONSE: [{}] {} {} completed - Status: {} - Processing Time: {} ms",
                LocalDateTime.now().format(formatter),
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                processingTime);
    }
}