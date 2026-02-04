package com.myecommerce.controller;

import com.myecommerce.dto.CartDto;
import com.myecommerce.dto.CartItemResponse;
import com.myecommerce.model.Cart;
import com.myecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(@RequestParam Long userId) {

        List<CartItemResponse> responses;
        try {
            responses = cartService.getCartItemsForUser(userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<?> addItems(@RequestParam Long userId, @RequestBody List<CartDto> items) {
        try {
            cartService.addOrUpdateCartItems(userId, items);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<?> updateQuantity(@RequestParam Long userId,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        try {
            cartService.updateQuantity(userId, productId, quantity);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> removeItem(@RequestParam Long userId, @RequestParam Long productId) {
        try {
            cartService.removeCartItem(userId, productId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestParam Long userId) {
        try {
            cartService.clearCart(userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.noContent().build();
    }
}
