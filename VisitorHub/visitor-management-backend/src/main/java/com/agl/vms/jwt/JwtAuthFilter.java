package com.agl.vms.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static Logger LOGGER = LoggerFactory.getLogger(JwtAuthFilter.class);
    @Value("${jwt.secret}")
    private String secretKey; // Replace with your secret key

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        LOGGER.info("Request path: " + requestPath);

        // Public endpoints that don't require JWT validation
        if (isPublicEndpoint(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Get the Authorization header
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.getWriter().write("Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7); // Remove "Bearer " prefix

        try {
            // Validate the JWT and extract claims
            Claims claims = Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token).getBody();

            // Set claims or user details in the request attribute for downstream use
            request.setAttribute("claims", claims);

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.getWriter().write("Invalid JWT token");
        }
    }

    private boolean isPublicEndpoint(HttpServletRequest request) {

        LOGGER.info("Checking Public Path: {}", request.getRequestURI());
        // List of public endpoint patterns
        String[] publicPaths = {
                "/ws/**",
                "/health",
                "/auth/**",
                "/visitors/email-fetch/**",
                "/visitors/image/**",
                "/visitors/visit-acceptance",
                "/visitors/visit-rejection",
                "/visitors/qr-form",
                "/visitors/qr-form/**",
                "/visitors/qr-form/departments",
                "/visitors/qr-form/employees",
                "/visitors/email-accept/**",
                "/visitors/email-reject/**",
                "/qrcode/generate-qr",
                "/visitors/fetchVisitor/**"
        };

        LOGGER.info("RequestPath: {}", request);
        // Iterate over the public paths and check for a match
        for (String pattern : publicPaths) {
            if (new AntPathRequestMatcher(pattern).matches(request)) {
                return true;
            }
        }

        return false;
    }
}
