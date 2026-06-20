package com.relatosdepapel.orders.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class OrderAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public OrderAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/orders");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = request.getHeader("accessToken");
        if (token == null || token.isBlank()) {
            token = request.getHeader("X-User-Jwt");
        }
        if (token == null || token.isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: missing JWT");
            return;
        }

        try {
            JwtUtil.JwtData decoded = jwtUtil.verifyToken(token);
            String subject = decoded.subject();
            String headerUserId = request.getHeader("X-User-Id");
            if (headerUserId == null || !headerUserId.equals(subject)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid user identity");
                return;
            }
            request.setAttribute("authenticatedUserId", subject);
            request.setAttribute("authenticatedUserEmail", decoded.email());
            filterChain.doFilter(request, response);
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
        }
    }
}
