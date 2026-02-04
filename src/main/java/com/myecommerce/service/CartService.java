package com.myecommerce.service;

import com.myecommerce.dto.CartDto;
import com.myecommerce.dto.CartItemResponse;
import com.myecommerce.model.Cart;
import com.myecommerce.model.Product;
import com.myecommerce.model.User;
import com.myecommerce.repository.CartRepository;
import com.myecommerce.repository.ProductRepository;
import com.myecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<Cart> getCartEntriesForUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return cartRepository.findByUserId(userId);
    }

    public List<CartItemResponse> getCartItemsForUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Cart> entries = cartRepository.findByUserId(userId);

        return entries.stream()
                .map(e -> {
                    Product p = productRepository.findById(e.getProductId()).orElse(null);
                    if (p == null) return null;
                    return CartItemResponse.builder()
                            .cartId(e.getId())
                            .productId(p.getId())
                            .name(p.getName())
                            .description(p.getDescription())
                            .price(p.getPrice())
                            .category(p.getCategory())
                            .imageUrl(p.getImageUrl())
                            .stockQuantity(p.getStockQuantity())
                            .quantity(e.getQuantity())
                            .build();
                })
                .filter(item -> item != null)
                .collect(Collectors.toList());
    }

    public void addOrUpdateCartItems(Long userId, List<CartDto> items) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        for (CartDto dto : items) {
            if (dto.getQuantity() == null || dto.getQuantity() < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1");
            }

            Long pid = dto.getProductId();
            if (!productRepository.existsById(pid)) {
                throw new IllegalArgumentException("Product not found: " + pid);
            }

            cartRepository.findByUserIdAndProductId(userId, pid).ifPresentOrElse(existing -> {
                existing.setQuantity(existing.getQuantity() + dto.getQuantity());
                cartRepository.save(existing);
            }, () -> {
                Cart c = Cart.builder()
                        .userId(userId)
                        .productId(pid)
                        .quantity(dto.getQuantity())
                        .build();
                cartRepository.save(c);
            });
        }
    }

    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity == null || quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Cart cart = cartRepository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new IllegalArgumentException("Cart entry not found"));

        cart.setQuantity(quantity);
        cartRepository.save(cart);
    }

    public void removeCartItem(Long userId, Long productId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!cartRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new IllegalArgumentException("Cart entry not found");
        }

        cartRepository.deleteByUserIdAndProductId(userId, productId);
    }

    public void clearCart(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        cartRepository.deleteByUserId(userId);
    }
}
