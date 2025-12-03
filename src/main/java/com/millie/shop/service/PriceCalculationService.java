package com.millie.shop.service;

import com.millie.shop.domain.Coupon;
import com.millie.shop.domain.Product;
import com.millie.shop.dto.PriceCalculationRequest;
import com.millie.shop.dto.PriceCalculationResponse;
import com.millie.shop.exception.CouponNotFoundException;
import com.millie.shop.exception.InvalidCouponException;
import com.millie.shop.exception.ProductNotFoundException;
import com.millie.shop.repository.CouponRepository;
import com.millie.shop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PriceCalculationService {

    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    public PriceCalculationResponse calculatePrice(PriceCalculationRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("상품을 찾을 수 없습니다."));

        BigDecimal originalPrice = product.getOriginalPrice();
        Integer quantity = request.getQuantity();
        BigDecimal originalTotalPrice = originalPrice.multiply(BigDecimal.valueOf(quantity));

        BigDecimal productDiscountAmount = calculateProductDiscount(product, quantity);
        BigDecimal priceAfterProductDiscount = originalTotalPrice.subtract(productDiscountAmount);

        BigDecimal couponDiscountAmount = BigDecimal.ZERO;
        String couponCode = null;

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Coupon coupon = couponRepository.findByCode(request.getCouponCode())
                    .orElseThrow(() -> new CouponNotFoundException("쿠폰을 찾을 수 없습니다."));

            validateCoupon(coupon, priceAfterProductDiscount);
            couponDiscountAmount = coupon.calculateDiscount(priceAfterProductDiscount);
            couponCode = coupon.getCode();
        }

        BigDecimal finalPrice = priceAfterProductDiscount.subtract(couponDiscountAmount);
        finalPrice = finalPrice.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        BigDecimal savedAmount = originalTotalPrice.subtract(finalPrice);

        return PriceCalculationResponse.builder()
                .productId(product.getId())
                .productName(product.getName())
                .quantity(quantity)
                .originalPrice(originalPrice)
                .originalTotalPrice(originalTotalPrice)
                .discountRate(product.getDiscountRate())
                .productDiscountAmount(productDiscountAmount)
                .priceAfterProductDiscount(priceAfterProductDiscount)
                .couponCode(couponCode)
                .couponDiscountAmount(couponDiscountAmount)
                .finalPrice(finalPrice)
                .savedAmount(savedAmount)
                .build();
    }

    private BigDecimal calculateProductDiscount(Product product, Integer quantity) {
        if (product.getDiscountRate() == null || product.getDiscountRate() == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalPrice = product.getOriginalPrice().multiply(BigDecimal.valueOf(quantity));
        BigDecimal discountAmount = totalPrice
                .multiply(BigDecimal.valueOf(product.getDiscountRate()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return discountAmount;
    }

    private void validateCoupon(Coupon coupon, BigDecimal purchaseAmount) {
        if (!coupon.getIsActive()) {
            throw new InvalidCouponException("사용할 수 없는 쿠폰입니다.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (!coupon.isValidAt(now)) {
            throw new InvalidCouponException("유효 기간이 아닌 쿠폰입니다.");
        }

        if (!coupon.canApply(purchaseAmount)) {
            throw new InvalidCouponException(
                    String.format("최소 구매 금액(%s원)을 충족하지 않습니다.", coupon.getMinPurchaseAmount()));
        }
    }
}
