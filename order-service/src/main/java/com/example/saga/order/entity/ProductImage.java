package com.example.saga.order.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "product_images", indexes = {
        @Index(name = "idx_product_images_product_code", columnList = "product_code")
})
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_code", nullable = false)
    private Product product;

    @Column(nullable = false, length = 500)
    private String imageUrl;

    @Column(length = 150)
    private String caption;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean primaryImage;

    protected ProductImage() {
    }

    public ProductImage(Product product, String imageUrl, String caption, int displayOrder, boolean primaryImage) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.displayOrder = displayOrder;
        this.primaryImage = primaryImage;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isPrimaryImage() {
        return primaryImage;
    }
}
