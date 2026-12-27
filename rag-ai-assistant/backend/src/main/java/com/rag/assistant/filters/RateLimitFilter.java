package com.rag.assistant.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(3)
public class RateLimitFilter implements Filter {
    private final Map<String,List<Long>> windows=new ConcurrentHashMap<>();
    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletRequest http=(HttpServletRequest)request;
        if(http.getRequestURI().startsWith("/api/")) {
            String key=http.getRemoteAddr();
            long now=System.currentTimeMillis();
            List<Long> times=windows.computeIfAbsent(key,k->Collections.synchronizedList(new ArrayList<>()));
            synchronized(times) {
                times.removeIf(t->now-t>60_000);
                if(times.size()>=60) {
                    ((HttpServletResponse)response).setStatus(429);
                    ((HttpServletResponse)response).getWriter().write("{\"error\":\"Rate limit exceeded\"}");
                    return;
                }
                times.add(now);
            }
        }
        chain.doFilter(request,response);
    }
}
