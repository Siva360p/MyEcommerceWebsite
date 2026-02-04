package com.myecommerce.service;

import com.myecommerce.model.Product;
import com.myecommerce.dto.WishlistItemResponse;
import com.myecommerce.model.User;
import com.myecommerce.model.Wishlist;
import com.myecommerce.repository.ProductRepository;
import com.myecommerce.repository.UserRepository;
import com.myecommerce.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistService {
    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /*
     * public List<Product> getProductsForUser(Long userId) {
     * User user = userRepository.findById(userId)
     * .orElseThrow(() -> new IllegalArgumentException("User not found"));
     * 
     * List<Wishlist> entries = wishlistRepository.findByUserId(userId);
     * 
     * return entries.stream()
     * .map(e -> productRepository.findById(e.getProductId()).orElse(null))
     * .filter(p -> p != null)
     * .collect(Collectors.toList());
     * }
     * 
     * public List<Wishlist> getWishlistEntriesForUser(Long userId) {
     * userRepository.findById(userId)
     * .orElseThrow(() -> new IllegalArgumentException("User not found"));
     * return wishlistRepository.findByUserId(userId);
     * }
     */
    public List<WishlistItemResponse> getWishlistItemsForUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Wishlist> entries = wishlistRepository.findByUserId(userId);

        return entries.stream()
                .map(e -> {
                    Product p = productRepository.findById(e.getProductId()).orElse(null);
                    if (p == null)
                        return null;
                    return WishlistItemResponse.builder()
                            .wishlistId(e.getId())
                            .productId(p.getId())
                            .name(p.getName())
                            .description(p.getDescription())
                            .price(p.getPrice())
                            .category(p.getCategory())
                            .imageUrl(p.getImageUrl())
                            .stockQuantity(p.getStockQuantity())
                            .build();
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
    }

    public void addProductsToWishlist(Long userId, List<Long> productIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        for (Long pid : productIds) {
            if (!productRepository.existsById(pid)) {
                throw new IllegalArgumentException("Product not found: " + pid);
            }

            if (!wishlistRepository.existsByUserIdAndProductId(userId, pid)) {
                Wishlist w = Wishlist.builder()
                        .userId(userId)
                        .productId(pid)
                        .build();
                wishlistRepository.save(w);
            }
        }
    }

    public void removeProductFromWishlist(Long userId, Long productId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new IllegalArgumentException("Wishlist entry not found");
        }

        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }
}
