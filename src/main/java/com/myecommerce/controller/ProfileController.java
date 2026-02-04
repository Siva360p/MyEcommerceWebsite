package com.myecommerce.controller;

import com.myecommerce.model.User;
import com.myecommerce.service.UserService;
import com.myecommerce.dto.WalletTopUpRequest;
import com.myecommerce.dto.UpdateEmailRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;

    @GetMapping("/wallet/{userId}")
    public ResponseEntity<BigDecimal> getWalletBalance(@PathVariable Long userId) {
        BigDecimal balance;
        try {
            balance = userService.getWalletBalance(userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/wallet/{userId}/add")
    public ResponseEntity<?> addToWallet(@PathVariable Long userId, @RequestBody @Valid WalletTopUpRequest req) {
        User updated;
        try {
            updated = userService.addToWallet(userId, req.getAmount());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/email/{userId}")
    public ResponseEntity<?> updateEmail(@PathVariable Long userId, @RequestBody @Valid UpdateEmailRequest req) {

        User updated;
        try {
            updated = userService.updateEmail(userId, req.getEmail());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok(updated);
    }
}
