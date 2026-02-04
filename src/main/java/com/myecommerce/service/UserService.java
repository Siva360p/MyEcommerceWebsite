package com.myecommerce.service;

import com.myecommerce.model.User;
import com.myecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User register(User user) {
        if (user.getEmail() == null) throw new IllegalArgumentException("Email is required");
        if (userRepository.findByEmail(user.getEmail()).isPresent()) throw new IllegalArgumentException("Email already in use");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getRoles() == null) user.setRoles("ROLE_USER");
        if (user.getWalletBalance() == null) user.setWalletBalance(BigDecimal.ZERO);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public BigDecimal getWalletBalance(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getWalletBalance();
    }

    public User addToWallet(Long userId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive");
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getWalletBalance() == null) user.setWalletBalance(BigDecimal.ZERO);
        user.setWalletBalance(user.getWalletBalance().add(amount));
        return userRepository.save(user);
    }

    public User updateEmail(Long userId, String newEmail) {
        if (newEmail == null) throw new IllegalArgumentException("Email is required");
        if (userRepository.findByEmail(newEmail).isPresent()) throw new IllegalArgumentException("Email already in use");
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setEmail(newEmail);
        return userRepository.save(user);
    }

    public User authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        
        return user;
    }
}
