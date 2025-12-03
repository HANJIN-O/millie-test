package com.millie.shop.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons", indexes = {
        @Index(name = "idx_coupon_code", columnList = "code", unique = true)
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType discountType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discountValue;

    @Column(precision = 10, scale = 2)
    private BigDecimal minPurchaseAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Column(nullable = false)
    private LocalDateTime validFrom;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    @Column(nullable = false)
    private Boolean isActive;

    @Builder
    public Coupon(String code, String name, DiscountType discountType,
                  BigDecimal discountValue, BigDecimal minPurchaseAmount,
                  BigDecimal maxDiscountAmount, LocalDateTime validFrom,
                  LocalDateTime validUntil, Boolean isActive) {
        this.code = code;
        this.name = name;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minPurchaseAmount = minPurchaseAmount != null ? minPurchaseAmount : BigDecimal.ZERO;
        this.maxDiscountAmount = maxDiscountAmount;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.isActive = isActive != null ? isActive : true;
    }

    public boolean isValidAt(LocalDateTime dateTime) {
        return isActive
                && !dateTime.isBefore(validFrom)
                && !dateTime.isAfter(validUntil);
    }

    public boolean canApply(BigDecimal purchaseAmount) {
        return isActive && purchaseAmount.compareTo(minPurchaseAmount) >= 0;
    }

    public BigDecimal calculateDiscount(BigDecimal price) {
        BigDecimal discount;

        if (discountType == DiscountType.PERCENTAGE) {
            discount = price.multiply(discountValue).divide(BigDecimal.valueOf(100));

            if (maxDiscountAmount != null && discount.compareTo(maxDiscountAmount) > 0) {
                discount = maxDiscountAmount;
            }
        } else {
            discount = discountValue;
        }

        return discount.min(price);
    }

    public enum DiscountType {
        PERCENTAGE,
        FIXED_AMOUNT
    }
}
