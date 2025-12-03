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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceCalculationServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private PriceCalculationService priceCalculationService;

    private Product product;
    private Coupon percentageCoupon;
    private Coupon fixedAmountCoupon;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .name("테스트 상품")
                .originalPrice(new BigDecimal("10000"))
                .stockQuantity(100)
                .discountRate(10)
                .build();

        percentageCoupon = Coupon.builder()
                .code("PERCENT10")
                .name("10% 할인 쿠폰")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .minPurchaseAmount(new BigDecimal("5000"))
                .maxDiscountAmount(new BigDecimal("2000"))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(30))
                .isActive(true)
                .build();

        fixedAmountCoupon = Coupon.builder()
                .code("FIXED1000")
                .name("1000원 할인 쿠폰")
                .discountType(Coupon.DiscountType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("1000"))
                .minPurchaseAmount(new BigDecimal("5000"))
                .maxDiscountAmount(null)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(30))
                .isActive(true)
                .build();
    }

    @Test
    @DisplayName("상품 할인율만 적용한 가격 계산")
    void calculatePrice_withProductDiscountOnly() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        PriceCalculationResponse response = priceCalculationService.calculatePrice(request);

        assertThat(response.getOriginalPrice()).isEqualByComparingTo(new BigDecimal("10000"));
        assertThat(response.getOriginalTotalPrice()).isEqualByComparingTo(new BigDecimal("10000"));
        assertThat(response.getProductDiscountAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getPriceAfterProductDiscount()).isEqualByComparingTo(new BigDecimal("9000.00"));
        assertThat(response.getFinalPrice()).isEqualByComparingTo(new BigDecimal("9000.00"));
    }

    @Test
    @DisplayName("상품 할인율과 퍼센트 쿠폰을 함께 적용한 가격 계산")
    void calculatePrice_withProductDiscountAndPercentageCoupon() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .couponCode("PERCENT10")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode("PERCENT10")).thenReturn(Optional.of(percentageCoupon));

        PriceCalculationResponse response = priceCalculationService.calculatePrice(request);

        assertThat(response.getOriginalTotalPrice()).isEqualByComparingTo(new BigDecimal("10000"));
        assertThat(response.getProductDiscountAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getPriceAfterProductDiscount()).isEqualByComparingTo(new BigDecimal("9000.00"));
        assertThat(response.getCouponDiscountAmount()).isEqualByComparingTo(new BigDecimal("900.00"));
        assertThat(response.getFinalPrice()).isEqualByComparingTo(new BigDecimal("8100.00"));
    }

    @Test
    @DisplayName("상품 할인율과 정액 쿠폰을 함께 적용한 가격 계산")
    void calculatePrice_withProductDiscountAndFixedCoupon() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .couponCode("FIXED1000")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode("FIXED1000")).thenReturn(Optional.of(fixedAmountCoupon));

        PriceCalculationResponse response = priceCalculationService.calculatePrice(request);

        assertThat(response.getOriginalTotalPrice()).isEqualByComparingTo(new BigDecimal("10000"));
        assertThat(response.getProductDiscountAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getPriceAfterProductDiscount()).isEqualByComparingTo(new BigDecimal("9000.00"));
        assertThat(response.getCouponDiscountAmount()).isEqualByComparingTo(new BigDecimal("1000"));
        assertThat(response.getFinalPrice()).isEqualByComparingTo(new BigDecimal("8000.00"));
    }

    @Test
    @DisplayName("여러 개 구매 시 가격 계산")
    void calculatePrice_withMultipleQuantity() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(3)
                .couponCode("FIXED1000")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode("FIXED1000")).thenReturn(Optional.of(fixedAmountCoupon));

        PriceCalculationResponse response = priceCalculationService.calculatePrice(request);

        assertThat(response.getQuantity()).isEqualTo(3);
        assertThat(response.getOriginalTotalPrice()).isEqualByComparingTo(new BigDecimal("30000"));
        assertThat(response.getProductDiscountAmount()).isEqualByComparingTo(new BigDecimal("3000.00"));
        assertThat(response.getPriceAfterProductDiscount()).isEqualByComparingTo(new BigDecimal("27000.00"));
        assertThat(response.getCouponDiscountAmount()).isEqualByComparingTo(new BigDecimal("1000"));
        assertThat(response.getFinalPrice()).isEqualByComparingTo(new BigDecimal("26000.00"));
    }

    @Test
    @DisplayName("존재하지 않는 상품으로 가격 계산 시 예외 발생")
    void calculatePrice_withNonExistentProduct_throwsException() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(999L)
                .quantity(1)
                .build();

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> priceCalculationService.calculatePrice(request))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("상품을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("존재하지 않는 쿠폰 코드로 가격 계산 시 예외 발생")
    void calculatePrice_withNonExistentCoupon_throwsException() {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .couponCode("INVALID")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> priceCalculationService.calculatePrice(request))
                .isInstanceOf(CouponNotFoundException.class)
                .hasMessage("쿠폰을 찾을 수 없습니다.");
    }

    @Test
    @DisplayName("비활성화된 쿠폰으로 가격 계산 시 예외 발생")
    void calculatePrice_withInactiveCoupon_throwsException() {
        Coupon inactiveCoupon = Coupon.builder()
                .code("INACTIVE")
                .name("비활성 쿠폰")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .minPurchaseAmount(BigDecimal.ZERO)
                .validFrom(LocalDateTime.now().minusDays(1))
                .validUntil(LocalDateTime.now().plusDays(30))
                .isActive(false)
                .build();

        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .couponCode("INACTIVE")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(couponRepository.findByCode("INACTIVE")).thenReturn(Optional.of(inactiveCoupon));

        assertThatThrownBy(() -> priceCalculationService.calculatePrice(request))
                .isInstanceOf(InvalidCouponException.class)
                .hasMessage("사용할 수 없는 쿠폰입니다.");
    }

    @Test
    @DisplayName("최소 구매 금액 미달 시 쿠폰 적용 불가")
    void calculatePrice_withBelowMinimumPurchase_throwsException() {
        Product cheapProduct = Product.builder()
                .name("저렴한 상품")
                .originalPrice(new BigDecimal("3000"))
                .stockQuantity(100)
                .discountRate(0)
                .build();

        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(1)
                .couponCode("FIXED1000")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(cheapProduct));
        when(couponRepository.findByCode("FIXED1000")).thenReturn(Optional.of(fixedAmountCoupon));

        assertThatThrownBy(() -> priceCalculationService.calculatePrice(request))
                .isInstanceOf(InvalidCouponException.class)
                .hasMessageContaining("최소 구매 금액");
    }
}
