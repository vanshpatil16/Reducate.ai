package com.rag.assistant.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@Order(2)
public class RequestLoggingFilter implements Filter {
    private static final Logger log=LoggerFactory.getLogger(RequestLoggingFilter.class);
    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletRequest http=(HttpServletRequest)request;
        long start=System.nanoTime();
        try { chain.doFilter(request,response); }
        finally {
            long ms=(System.nanoTime()-start)/1_000_000;
            log.info("method={} path={} durationMs={}",http.getMethod(),http.getRequestURI(),ms);
        }
    }
}
