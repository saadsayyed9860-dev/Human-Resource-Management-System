package com.example.hrms.config;

import com.example.hrms.model.User;
import com.example.hrms.repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String requestURI = request.getRequestURI();
        System.out.println("🔍 Processing request: " + requestURI);

        // Public endpoints - skip filter
        if (isPublicEndpoint(requestURI)) {
            System.out.println("✅ Public endpoint, skipping filter");
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        System.out.println("🔍 Auth Header: " + (authHeader != null ? "Present" : "Missing"));

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("❌ No valid auth header");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = authHeader.substring(7);
            System.out.println("🔍 Token: " + jwt.substring(0, Math.min(20, jwt.length())) + "...");

            String username = jwtService.extractUsername(jwt);
            System.out.println("🔍 Username from token: " + username);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Try to get role from token first
                String roleFromToken = jwtService.extractRole(jwt);
                System.out.println("🔍 Role from token: " + roleFromToken);

                User user = userRepository.findByUsername(username).orElse(null);

                if (user != null) {
                    System.out.println("🔍 User from DB: " + user.getUsername() + ", Role: " + user.getRole());

                    if (jwtService.validateToken(jwt, user.getUsername())) {
                        System.out.println("✅ Token validated successfully");

                        List<GrantedAuthority> authorities = new ArrayList<>();

                        // Use role from token if available, otherwise from DB
                        if (roleFromToken != null) {
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleFromToken));
                            System.out.println("✅ Using role from token: " + roleFromToken);
                        } else {
                            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                            System.out.println("✅ Using role from DB: " + user.getRole());
                        }

                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(user.getUsername(), null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(authToken);

                        System.out.println("✅ Authentication set for: " + username);
                        System.out.println("✅ Authorities: " + authorities);
                    } else {
                        System.out.println("❌ Token validation failed");
                    }
                } else {
                    System.out.println("❌ User not found in DB: " + username);
                }
            }
        } catch (ExpiredJwtException e) {
            System.out.println("❌ Token expired: " + e.getMessage());
        } catch (MalformedJwtException | SignatureException e) {
            System.out.println("❌ Invalid token: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ JWT processing error: " + e.getMessage());
            e.printStackTrace();
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicEndpoint(String uri) {
        return uri != null && (
                uri.startsWith("/v3/api-docs") ||
                        uri.startsWith("/swagger-ui") ||
                        uri.startsWith("/swagger-ui.html") ||
                        uri.equals("/api/auth/login") ||
                        uri.equals("/api/auth/register") ||
                        uri.equals("/api/auth/forgot-password")
        );
    }
}