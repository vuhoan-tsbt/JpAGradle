package com.example.saga.inventory.config;

import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.repository.ProductInventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedProducts(ProductInventoryRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new ProductInventory("IPHONE-15", "iPhone 15 Pro", 5),
                        new ProductInventory("MACBOOK-M3", "MacBook Pro M3", 2),
                        new ProductInventory("AIRPODS-PRO", "AirPods Pro 2", 10)
                ));
                log.info("Seeded sample inventory products: IPHONE-15 (5), MACBOOK-M3 (2), AIRPODS-PRO (10)");
            }
        };
    }
}
