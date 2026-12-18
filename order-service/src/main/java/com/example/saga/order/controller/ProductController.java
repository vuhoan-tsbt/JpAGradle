package com.example.saga.order.controller;

import com.example.saga.common.web.PageResponse;
import com.example.saga.order.entity.Product;
import com.example.saga.order.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public PageResponse<Product> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 60);
        int safePage = Math.max(page, 0);
        Sort sort = resolveSort(sortBy);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        Page<Product> result = productRepository.search(keyword, category, minPrice, maxPrice, pageable);
        return PageResponse.from(result);
    }

    @GetMapping("/{productCode}")
    public Product getProductDetail(@PathVariable String productCode) {
        return productRepository.findById(productCode.toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm: " + productCode));
    }

    private Sort resolveSort(String sortBy) {
        return switch (sortBy == null ? "newest" : sortBy.toLowerCase()) {
            case "price_asc", "price-asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc", "price-desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "releaseDate");
            default -> Sort.by(Sort.Direction.DESC, "releaseDate").and(Sort.by(Sort.Direction.ASC, "productCode"));
        };
    }
}
