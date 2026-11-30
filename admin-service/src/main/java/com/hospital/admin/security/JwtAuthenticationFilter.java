package com.hospital.admin.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Value("${hospital.security.jwt.enabled:false}")
    private boolean jwtEnabled;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                DecodedJWT jwt = JWT.decode(auth.substring(7).trim());
                if (jwt.getExpiresAt() == null || !jwt.getExpiresAt().before(new Date())) {
                    String user = jwt.getClaim("cognito:username").asString();
                    if (user == null) user = jwt.getSubject();
                    if (user == null) user = "authenticated";
                    List<SimpleGrantedAuthority> auths = new ArrayList<>();
                    List<String> groups = jwt.getClaim("cognito:groups").asList(String.class);
                    if (groups != null) groups.forEach(g -> auths.add(new SimpleGrantedAuthority("ROLE_" + g.toUpperCase())));
                    else auths.add(new SimpleGrantedAuthority("ROLE_USER"));
                    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user, null, auths));
                }
            } catch (Exception e) { log.warn("JWT decode error: {}", e.getMessage()); }
        } else if (!jwtEnabled) {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("dev-user", null, Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))));
        }
        chain.doFilter(req, res);
    }
}
