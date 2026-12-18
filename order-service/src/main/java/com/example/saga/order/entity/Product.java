package com.example.saga.order.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(length = 50)
    private String productCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(length = 500)
    private String specs;

    @Column(length = 40)
    private String badge;

    @Column
    private LocalDate releaseDate;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("displayOrder ASC")
    private List<ProductImage> images = new ArrayList<>();

    protected Product() {
    }

    public Product(
            String productCode,
            String name,
            String category,
            BigDecimal price,
            String description,
            String specs,
            String badge,
            LocalDate releaseDate
    ) {
        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.specs = specs;
        this.badge = badge;
        this.releaseDate = releaseDate != null ? releaseDate : LocalDate.now();
    }

    public void addImage(String imageUrl, String caption, int displayOrder, boolean primaryImage) {
        this.images.add(new ProductImage(this, imageUrl, caption, displayOrder, primaryImage));
    }

    public void clearImages() {
        this.images.clear();
    }

    public String getProductCode() {
        return productCode;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getSpecs() {
        return specs;
    }

    public String getBadge() {
        return badge;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public List<ProductImage> getImages() {
        return images;
    }
}
