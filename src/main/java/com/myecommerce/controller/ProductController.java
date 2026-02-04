package com.myecommerce.controller;

import com.myecommerce.model.Product;
import com.myecommerce.service.ProductService;
import com.myecommerce.dto.ProductRequest;
import com.myecommerce.dto.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category) {

        List<Product> products;

        if (name != null && category != null) {
            products = productService.filterByNameAndCategory(name, category);
        } else if (name != null) {
            products = productService.filterByName(name);
        } else if (category != null) {
            products = productService.filterByCategory(category);
        } else {
            products = productService.getAllProducts();
        }

        List<ProductResponse> responses = products.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<?> createProduct(
            @RequestParam Long userId,
            @RequestBody @Valid ProductRequest request) {
        Product product;
        try {
            product = productService.createProduct(userId, request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

        return ResponseEntity.ok(mapToResponse(product));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(
            @RequestParam Long userId,
            @PathVariable Long productId,
            @RequestBody @Valid ProductRequest request) {

        Product product;
        try {
            product = productService.updateProduct(userId, productId, request);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok(mapToResponse(product));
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
