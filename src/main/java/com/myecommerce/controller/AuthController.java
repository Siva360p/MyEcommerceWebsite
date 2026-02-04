package com.myecommerce.controller;

import com.myecommerce.model.User;
import com.myecommerce.service.UserService;
import com.myecommerce.util.JwtTokenProvider;
import com.myecommerce.dto.RegisterRequest;
import com.myecommerce.dto.LoginRequest;
import com.myecommerce.dto.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest req) {
        User user = User.builder()
                .username(req.getUsername())
                .password(req.getPassword())
                .email(req.getEmail())
                .roles(req.getRoles())
                .build();
        User saved;
        try {
            saved = userService.register(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.ok(saved);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest req) {
        User user;
        try {
            user = userService.authenticate(req.getUsername(), req.getPassword());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getId());
        LoginResponse response = LoginResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .roles(user.getRoles())
                .token(token)
                .message("Login successful")
                .build();
        return ResponseEntity.ok(response);
    }
}
