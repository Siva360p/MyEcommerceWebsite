package com.myecommerce.controller;

import com.myecommerce.dto.ProductResponse;
import com.myecommerce.dto.WishlistItemResponse;
import com.myecommerce.model.Product;
import com.myecommerce.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {
    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<List<WishlistItemResponse>> getWishlist(@RequestParam Long userId) {
        List<WishlistItemResponse> responses;
        try {
            responses = wishlistService.getWishlistItemsForUser(userId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<?> addProducts(@RequestParam Long userId, @RequestBody List<Long> productIds) {
        try {
            wishlistService.addProductsToWishlist(userId, productIds);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> removeProduct(@RequestParam Long userId, @RequestParam Long productId) {
        try {
            wishlistService.removeProductFromWishlist(userId, productId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.noContent().build();
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .imageUrl(product.getImageUrl())
                .stockQuantity(product.getStockQuantity())
                .build();
    }
}
