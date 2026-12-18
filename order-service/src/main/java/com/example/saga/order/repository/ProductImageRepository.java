package com.example.saga.order.repository;

import com.example.saga.order.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    long countByProduct_ProductCode(String productCode);
}
