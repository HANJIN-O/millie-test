package com.millie.shop.controller;

import com.millie.shop.dto.ApiResponse;
import com.millie.shop.dto.PageResponse;
import com.millie.shop.dto.PriceCalculationRequest;
import com.millie.shop.dto.PriceCalculationResponse;
import com.millie.shop.dto.ProductResponse;
import com.millie.shop.service.PriceCalculationService;
import com.millie.shop.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Product", description = "상품 관리 API")
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final PriceCalculationService priceCalculationService;

    @Operation(summary = "상품 목록 조회", description = "전체 상품 목록을 페이징하여 조회합니다.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getProducts(
            @Parameter(description = "페이지 번호 (0부터 시작)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "정렬 기준") @RequestParam(defaultValue = "id") String sort,
            @Parameter(description = "정렬 방향") @RequestParam(defaultValue = "ASC") String direction
    ) {
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<ProductResponse> products = productService.getAllProducts(pageable);
        PageResponse<ProductResponse> pageResponse = PageResponse.from(products);

        return ResponseEntity.ok(ApiResponse.success(pageResponse));
    }

    @Operation(summary = "상품 상세 조회", description = "특정 상품의 상세 정보를 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProduct(
            @Parameter(description = "상품 ID") @PathVariable Long id
    ) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @Operation(
            summary = "상품 가격 계산",
            description = "상품의 할인율과 쿠폰을 적용한 최종 판매가를 계산합니다."
    )
    @PostMapping("/calculate-price")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> calculatePrice(
            @Valid @RequestBody PriceCalculationRequest request
    ) {
        PriceCalculationResponse response = priceCalculationService.calculatePrice(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
