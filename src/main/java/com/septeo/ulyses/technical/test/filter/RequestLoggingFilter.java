package com.septeo.ulyses.technical.test.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RequestLoggingFilter implements Filter {

    private static final Logger apiLogger = LoggerFactory.getLogger("API_REQUESTS");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();
        LocalDateTime requestDateTime = LocalDateTime.now();
        String method = httpRequest.getMethod();
        String url = httpRequest.getRequestURL().toString();
        String queryString = httpRequest.getQueryString();

        if (queryString != null) {
            url += "?" + queryString;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            long processingTime = System.currentTimeMillis() - startTime;
            int statusCode = httpResponse.getStatus();

            apiLogger.info("{} | {} | {} | {} | {}ms",
                    requestDateTime.format(DATE_FORMATTER),
                    method,
                    url,
                    statusCode,
                    processingTime
            );
        }
    }

    @Override
    public void init(FilterConfig filterConfig) {
        apiLogger.info("RequestLoggingFilter inicializado");
    }

    @Override
    public void destroy() {
        apiLogger.info("RequestLoggingFilter destruido");
    }
}
