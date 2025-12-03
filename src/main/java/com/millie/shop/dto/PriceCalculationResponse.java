package com.millie.shop.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PriceCalculationResponse {
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal originalPrice;
    private BigDecimal originalTotalPrice;
    private Integer discountRate;
    private BigDecimal productDiscountAmount;
    private BigDecimal priceAfterProductDiscount;
    private String couponCode;
    private BigDecimal couponDiscountAmount;
    private BigDecimal finalPrice;
    private BigDecimal savedAmount;
}
