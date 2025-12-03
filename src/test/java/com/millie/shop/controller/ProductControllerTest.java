package com.millie.shop.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.millie.shop.dto.PriceCalculationRequest;
import com.millie.shop.dto.PriceCalculationResponse;
import com.millie.shop.dto.ProductResponse;
import com.millie.shop.service.PriceCalculationService;
import com.millie.shop.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private PriceCalculationService priceCalculationService;

    @Test
    @DisplayName("상품 목록 조회 API 테스트")
    void getProducts() throws Exception {
        ProductResponse productResponse = ProductResponse.builder()
                .id(1L)
                .name("테스트 상품")
                .description("테스트 상품 설명")
                .originalPrice(new BigDecimal("10000"))
                .discountRate(10)
                .discountedPrice(new BigDecimal("9000"))
                .stockQuantity(100)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Page<ProductResponse> page = new PageImpl<>(List.of(productResponse), PageRequest.of(0, 20), 1);

        when(productService.getAllProducts(any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].id").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("테스트 상품"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("상품 상세 조회 API 테스트")
    void getProduct() throws Exception {
        ProductResponse productResponse = ProductResponse.builder()
                .id(1L)
                .name("테스트 상품")
                .description("테스트 상품 설명")
                .originalPrice(new BigDecimal("10000"))
                .discountRate(10)
                .discountedPrice(new BigDecimal("9000"))
                .stockQuantity(100)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productService.getProductById(1L)).thenReturn(productResponse);

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("테스트 상품"));
    }

    @Test
    @DisplayName("가격 계산 API 테스트")
    void calculatePrice() throws Exception {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(1L)
                .quantity(2)
                .couponCode("TEST10")
                .build();

        PriceCalculationResponse response = PriceCalculationResponse.builder()
                .productId(1L)
                .productName("테스트 상품")
                .quantity(2)
                .originalPrice(new BigDecimal("10000"))
                .originalTotalPrice(new BigDecimal("20000"))
                .discountRate(10)
                .productDiscountAmount(new BigDecimal("2000"))
                .priceAfterProductDiscount(new BigDecimal("18000"))
                .couponCode("TEST10")
                .couponDiscountAmount(new BigDecimal("1800"))
                .finalPrice(new BigDecimal("16200"))
                .savedAmount(new BigDecimal("3800"))
                .build();

        when(priceCalculationService.calculatePrice(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/products/calculate-price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.finalPrice").value(16200))
                .andExpect(jsonPath("$.data.savedAmount").value(3800));
    }

    @Test
    @DisplayName("가격 계산 API - 필수 파라미터 누락 시 실패")
    void calculatePrice_withMissingParameters() throws Exception {
        PriceCalculationRequest request = PriceCalculationRequest.builder()
                .productId(null)
                .quantity(null)
                .build();

        mockMvc.perform(post("/api/v1/products/calculate-price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
