package com.aurayard.service;

import com.aurayard.dto.AuthRequest;
import com.aurayard.dto.AuthResponse;
import com.aurayard.dto.RegisterRequest;
import com.aurayard.model.Role;
import com.aurayard.model.User;
import com.aurayard.repository.UserRepository;
import com.aurayard.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse login(AuthRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new BadCredentialsException("Username e password sao obrigatorios.");
        }

        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtProvider.generateToken(userDetails);
        return new AuthResponse(token);
    }

    public AuthResponse register(RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().isBlank()) {
            throw new BadCredentialsException("Username e password sao obrigatorios.");
        }

        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new RuntimeException("Ja existe um utilizador com esse username.");
        }

        Role role = request.role() == null ? Role.OPERATOR : request.role();

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtProvider.generateToken(savedUser);
        return new AuthResponse(token);
    }
}
