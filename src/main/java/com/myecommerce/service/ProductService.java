package com.myecommerce.service;

import com.myecommerce.model.Product;
import com.myecommerce.model.User;
import com.myecommerce.repository.ProductRepository;
import com.myecommerce.repository.UserRepository;
import com.myecommerce.dto.ProductRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> filterByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> filterByCategory(String category) {
        return productRepository.findByCategoryIgnoreCase(category);
    }

    public List<Product> filterByNameAndCategory(String name, String category) {
        return productRepository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category);
    }

    public Product createProduct(Long userId, ProductRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!isAdmin(user)) {
            throw new IllegalArgumentException("Only admin and seller users can create products");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .imageUrl(request.getImageUrl())
                .stockQuantity(request.getStockQuantity())
                .build();

        return productRepository.save(product);
    }

    public Product updateProduct(Long userId, Long productId, ProductRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!isAdmin(user)) {
            throw new IllegalArgumentException("Only admin and seller users can update products");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        product.setStockQuantity(request.getStockQuantity());

        return productRepository.save(product);
    }

    private boolean isAdmin(User user) {
        return user.getRoles() != null
                && (user.getRoles().contains("ROLE_ADMIN") | user.getRoles().contains("ROLE_SELLER"));
    }
}
