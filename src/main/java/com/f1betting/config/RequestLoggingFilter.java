package com.f1betting.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RequestLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String query = req.getQueryString() != null ? "?" + req.getQueryString() : "";
        long start = System.currentTimeMillis();

        log.info("--> {} {}{}", req.getMethod(), req.getRequestURI(), query);

        try {
            chain.doFilter(request, response);
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("<-- {} {}{} | status={} | {}ms",
                    req.getMethod(), req.getRequestURI(), query, res.getStatus(), elapsed);
        }
    }
}

