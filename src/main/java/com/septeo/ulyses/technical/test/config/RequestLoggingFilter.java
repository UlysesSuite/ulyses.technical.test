package com.septeo.ulyses.technical.test.config;

import com.septeo.ulyses.technical.test.infra.Logger;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filters every request received, including those
 * rejected by other filters later in the filter chain.
 *
 **/
public class RequestLoggingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        long startTime = System.currentTimeMillis();

        chain.doFilter(request, response);

        long endTime = System.currentTimeMillis();
        long processingTimeMs = endTime - startTime;

        String httpMethod = httpRequest.getMethod();
        String url = httpRequest.getRequestURI();
        int statusCode = httpResponse.getStatus();

        Logger.writeLog(httpMethod, url, statusCode, processingTimeMs);
    }

    @Override
    public void destroy() {
    }
}
