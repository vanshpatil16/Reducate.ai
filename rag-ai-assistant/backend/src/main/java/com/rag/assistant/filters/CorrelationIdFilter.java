package com.rag.assistant.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.UUID;

@Component
@Order(1)
public class CorrelationIdFilter implements Filter {
    public static final String HEADER="X-Correlation-ID";
    @Override
    public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)
            throws IOException,ServletException {
        HttpServletRequest http=(HttpServletRequest)request;
        HttpServletResponse httpResponse=(HttpServletResponse)response;
        String id=http.getHeader(HEADER);
        if(id==null||id.isBlank())id=UUID.randomUUID().toString();
        httpResponse.setHeader(HEADER,id);
        chain.doFilter(request,response);
    }
}
