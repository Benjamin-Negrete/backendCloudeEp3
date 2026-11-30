package com.hospital.patient.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Value("${hospital.security.jwt.enabled:false}")
    private boolean jwtEnabled;

    @Value("${hospital.security.jwt.issuer:}")
    private String jwtIssuer;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                DecodedJWT decodedJWT = JWT.decode(token);

                // Check expiration
                if (decodedJWT.getExpiresAt() != null && decodedJWT.getExpiresAt().before(new Date())) {
                    log.warn("JWT token has expired");
                    filterChain.doFilter(request, response);
                    return;
                }

                // Extract username: cognito:username claim or subject
                String username = decodedJWT.getClaim("cognito:username").asString();
                if (username == null || username.isEmpty()) {
                    username = decodedJWT.getSubject();
                }

                // Extract cognito:groups as ROLE_ authorities
                List<SimpleGrantedAuthority> authorities = Collections.emptyList();
                List<String> groups = decodedJWT.getClaim("cognito:groups").asList(String.class);
                if (groups != null && !groups.isEmpty()) {
                    authorities = groups.stream()
                            .map(group -> new SimpleGrantedAuthority("ROLE_" + group))
                            .collect(Collectors.toList());
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("Authenticated user: {} with roles: {}", username, authorities);

            } catch (Exception e) {
                log.error("Error decoding JWT token: {}", e.getMessage());
            }
        } else if (!jwtEnabled) {
            // No token and JWT is disabled: set default dev-user authentication
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            "dev-user", null,
                            List.of(new SimpleGrantedAuthority("ROLE_USER"),
                                    new SimpleGrantedAuthority("ROLE_ADMIN")));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("JWT disabled - using default dev-user authentication");
        }

        filterChain.doFilter(request, response);
    }
}
