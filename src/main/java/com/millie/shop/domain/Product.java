package com.millie.shop.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(nullable = false)
    private Integer stockQuantity;

    @Column(nullable = false)
    private Integer discountRate;

    @Builder
    public Product(String name, String description, BigDecimal originalPrice,
                   Integer stockQuantity, Integer discountRate) {
        this.name = name;
        this.description = description;
        this.originalPrice = originalPrice;
        this.stockQuantity = stockQuantity;
        this.discountRate = discountRate != null ? discountRate : 0;
    }

    public BigDecimal calculateDiscountedPrice() {
        if (discountRate == null || discountRate == 0) {
            return originalPrice;
        }
        BigDecimal discountAmount = originalPrice
                .multiply(BigDecimal.valueOf(discountRate))
                .divide(BigDecimal.valueOf(100));
        return originalPrice.subtract(discountAmount);
    }

    public void updateStock(Integer quantity) {
        this.stockQuantity = quantity;
    }

    public void decreaseStock(Integer quantity) {
        if (this.stockQuantity < quantity) {
            throw new IllegalStateException("재고가 부족합니다.");
        }
        this.stockQuantity -= quantity;
    }
}
