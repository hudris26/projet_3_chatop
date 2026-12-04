package com.chatop.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.chatop.repository.UserRepository;
import com.chatop.security.JwtService;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import com.chatop.entity.User;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
        JwtService jwtService,
        UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain)
        throws ServletException, IOException {

            String authorizationHeader = request.getHeader("Authorization");

            if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = authorizationHeader.substring(7);

            try {
                String email = jwtService.extractEmail(token);

                Optional<User> userOptional = userRepository.findByEmail(email);

            if (userOptional.isPresent() && SecurityContextHolder.getContext().getAuthentication() == null) {

                User user = userOptional.get();

                UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                user,
                null,
                java.util.Collections.emptyList());

                authentication.setDetails(
                new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            } catch (RuntimeException ignored) {
                SecurityContextHolder.clearContext();
            }

            filterChain.doFilter(request, response);
    }
}