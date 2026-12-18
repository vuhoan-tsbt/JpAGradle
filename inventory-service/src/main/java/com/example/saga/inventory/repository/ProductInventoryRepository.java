package com.example.saga.inventory.repository;

import com.example.saga.inventory.entity.ProductInventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProductInventoryRepository extends JpaRepository<ProductInventory, String> {

    @Query("""
            SELECT p FROM ProductInventory p
            WHERE :keyword IS NULL OR :keyword = ''
               OR LOWER(p.productCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY p.productCode ASC
            """)
    Page<ProductInventory> search(@Param("keyword") String keyword, Pageable pageable);

    List<ProductInventory> findByProductCodeIn(Collection<String> codes);
}
