package com.petmily.global.auth;

import java.io.IOException;
import java.util.Collections;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public final class LocalMemberFilter extends OncePerRequestFilter {
    public static final String HEADER = "X-Member-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        var context = SecurityContextHolder.getContext();
        if (context.getAuthentication() == null && request.getHeader("Authorization") == null) {
            var headers = Collections.list(request.getHeaders(HEADER));
            if (headers.size() == 1) {
                Long id = LoginMemberArgumentResolver.parseId(headers.getFirst());
                if (id != null) context.setAuthentication(new LocalMemberAuthentication(id));
            }
        }
        chain.doFilter(request, response);
    }
}
