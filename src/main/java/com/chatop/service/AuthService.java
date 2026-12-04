package com.chatop.service;

import org.springframework.stereotype.Service;
import com.chatop.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.chatop.security.JwtService;
import com.chatop.dto.auth.RegisterRequest;
import com.chatop.entity.User;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.chatop.dto.auth.AuthResponse;
import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;
import com.chatop.dto.auth.LoginRequest;


@Service 
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email already registered");
        }

        LocalDateTime now = LocalDateTime.now();

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userRepository.save(user);

        AuthResponse response = new AuthResponse();
        response.setToken(jwtService.generateToken(user.getEmail()));
        return response;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        AuthResponse response = new AuthResponse();
        response.setToken(jwtService.generateToken(user.getEmail()));
        return response;
    }
}
