# API 명세서

## 기본 정보

- **Base URL**: `http://localhost:8080/api/v1`
- **Content-Type**: `application/json`

## 공통 응답 형식

### 성공 응답

```json
{
  "success": true,
  "data": { ... },
  "message": null
}
```

### 에러 응답

```json
{
  "timestamp": "2025-12-03T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "상품을 찾을 수 없습니다.",
  "path": "/api/v1/products/999"
}
```

## API 엔드포인트

### 1. 상품 목록 조회

**Endpoint**: `GET /products`

**Query Parameters**

| 파라미터 | 타입 | 필수 | 기본값 | 설명 |
|---------|------|------|--------|------|
| page | integer | No | 0 | 페이지 번호 |
| size | integer | No | 20 | 페이지 크기 |
| sort | string | No | id | 정렬 기준 |
| direction | string | No | ASC | 정렬 방향 |

**Example Response**

```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "name": "노트북",
        "originalPrice": 1500000.00,
        "discountRate": 10,
        "discountedPrice": 1350000.00,
        "stockQuantity": 50
      }
    ],
    "page": 0,
    "size": 10,
    "totalElements": 10,
    "totalPages": 1
  }
}
```

### 2. 상품 상세 조회

**Endpoint**: `GET /products/{id}`

**Example Response**

```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "노트북",
    "description": "고성능 프로그래밍용 노트북",
    "originalPrice": 1500000.00,
    "discountRate": 10,
    "discountedPrice": 1350000.00,
    "stockQuantity": 50
  }
}
```

### 3. 가격 계산

**Endpoint**: `POST /products/calculate-price`

**Request Body**

```json
{
  "productId": 1,
  "quantity": 2,
  "couponCode": "WELCOME10"
}
```

**Request Fields**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| productId | long | Yes | 상품 ID |
| quantity | integer | Yes | 수량 (양수) |
| couponCode | string | No | 쿠폰 코드 |

**Example Response**

```json
{
  "success": true,
  "data": {
    "productId": 1,
    "productName": "노트북",
    "quantity": 2,
    "originalPrice": 1500000.00,
    "originalTotalPrice": 3000000.00,
    "discountRate": 10,
    "productDiscountAmount": 300000.00,
    "priceAfterProductDiscount": 2700000.00,
    "couponCode": "WELCOME10",
    "couponDiscountAmount": 270000.00,
    "finalPrice": 2430000.00,
    "savedAmount": 570000.00
  }
}
```

**Response Fields**

| 필드 | 설명 |
|------|------|
| originalPrice | 상품 원가 |
| originalTotalPrice | 원가 합계 |
| productDiscountAmount | 상품 할인 금액 |
| priceAfterProductDiscount | 상품 할인 후 가격 |
| couponDiscountAmount | 쿠폰 할인 금액 |
| finalPrice | 최종 판매가 |
| savedAmount | 총 절약 금액 |

## 가격 계산 예시

### 예시 1: 상품 할인만

- 원가: 1,500,000원
- 할인율: 10%
- **최종 가격: 1,350,000원**

### 예시 2: 상품 할인 + 쿠폰

- 원가: 1,500,000원
- 상품 할인 (10%): 150,000원
- 상품 할인 후: 1,350,000원
- 쿠폰 할인 (10%): 135,000원 → 최대 30,000원 제한
- **최종 가격: 1,320,000원**

## 에러 코드

| Status | Error | 설명 |
|--------|-------|------|
| 400 | Bad Request | 유효성 검증 실패 |
| 404 | Not Found | 리소스를 찾을 수 없음 |
| 500 | Internal Server Error | 서버 오류 |
