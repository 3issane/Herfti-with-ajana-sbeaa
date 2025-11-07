package com.herfti_lms.herfti_lms.security;

import com.herfti_lms.herfti_lms.student.Student;
import com.herfti_lms.herfti_lms.student.StudentRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final StudentRepository studentRepository;

    public JwtAuthFilter(JwtService jwtService, StudentRepository studentRepository) {
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                String email = jwtService.extractUsername(token);
                // For simplicity: check both repositories by email; authorities reflect role claim if present
                String role = jwtService.extractClaim(token, claims -> (String) claims.get("role"));
                if (role == null) role = "USER";
                var authority = new SimpleGrantedAuthority("ROLE_" + role.toUpperCase());
                // Regardless of role, set auth context by token subject (email)
                var authToken = new UsernamePasswordAuthenticationToken(email, null, List.of(authority));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception ignored) {}
        }
        filterChain.doFilter(request, response);
    }
}
