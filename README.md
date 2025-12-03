# Millie Shop API

쇼핑몰 상품 관리 RESTful API 프로젝트입니다.

## 프로젝트 개요

이 프로젝트는 쇼핑몰의 상품 조회 및 가격 계산 기능을 제공하는 백엔드 API입니다.
상품 할인율과 쿠폰을 적용한 최종 판매가를 계산하는 비즈니스 로직을 포함합니다.

## 기술 스택

- **Language**: Java 21
- **Framework**: Spring Boot 3.5.8
- **Build Tool**: Gradle (Kotlin DSL)
- **Database**: MySQL 8.0.44
- **ORM**: Spring Data JPA (Hibernate)
- **Cache**: Caffeine (In-Memory)
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Test**: JUnit 5, Mockito, Spring Test

## 주요 기능

1. **상품 목록 조회**
   - 페이징 및 정렬 지원
   - 재고 있는 상품만 필터링 조회

2. **상품 상세 조회**
   - 할인이 적용된 가격 정보 제공
   - 캐싱을 통한 조회 성능 최적화

3. **가격 계산**
   - 상품 할인율 적용
   - 쿠폰 할인 적용 (정액/정률)
   - 최종 판매가 및 절약 금액 계산

## 아키텍처 설계

### 계층형 아키텍처 (Layered Architecture)

```
Controller Layer (API 요청 처리)
       ↓
Service Layer (비즈니스 로직)
       ↓
Repository Layer (데이터 액세스)
       ↓
Domain Layer (엔티티)
```

### 핵심 설계 원칙

1. **단일 책임 원칙 (SRP)**
   - 각 클래스는 하나의 책임만 가짐
   - PriceCalculationService: 가격 계산 전담
   - ProductService: 상품 조회 전담

2. **도메인 주도 설계 (DDD) 요소**
   - Product, Coupon 엔티티에 비즈니스 로직 포함
   - 엔티티가 자신의 상태를 관리

3. **성능 최적화**
    - 캐싱: Caffeine 캐시 (TTL: 10분, 최대 1000개)
    - 커넥션 풀: HikariCP (최대 10개)
    - 페이지네이션: 대량 데이터 조회 최적화
    - 인덱스: 자주 조회되는 컬럼에 인덱스 설정


4. **테스트 용이성 및 확장성**
   - 객체지향 및 도메인주도 설계의 요소를 내포하여 확장가능성과 테스트 용이성 향상


## 프로젝트 구조

```
millie-test/
├── src/
│   ├── main/
│   │   ├── java/com/millie/shop/
│   │   │   ├── config/          # 설정 클래스
│   │   │   ├── controller/      # REST API 컨트롤러
│   │   │   ├── domain/          # 엔티티 (도메인 모델)
│   │   │   ├── dto/             # 데이터 전송 객체
│   │   │   ├── exception/       # 예외 처리
│   │   │   ├── repository/      # 데이터 액세스 레이어
│   │   │   ├── service/         # 비즈니스 로직
│   │   │   └── ShopApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/millie/shop/
├── db/
│   ├── schema.sql
│   └── data.sql
└── build.gradle.kts
```

## 핵심 비즈니스 로직

### 가격 계산 로직 (PriceCalculationService:26-82)

가격 계산은 다음 순서로 진행됩니다:

1. **상품 원가 계산**: 원가 × 수량
2. **상품 할인 적용**: 상품 할인율 적용
3. **쿠폰 할인 적용**: 정률/정액 쿠폰 적용
4. **최종 가격 계산**: 할인 후 가격 - 쿠폰 할인액

### 금액 계산 정확성

- `BigDecimal` 사용으로 부동소수점 오차 방지
- `RoundingMode.HALF_UP` 적용

## 시작하기

### 사전 요구사항

- JDK 21
- MySQL 8.0.44
- Gradle 8.x

### 데이터베이스 설정

```bash
mysql -u root -p < db/schema.sql
mysql -u root -p < db/data.sql
```

### 애플리케이션 실행

1. `application.yml` 파일에서 데이터베이스 연결 정보 수정

2. 애플리케이션 빌드 및 실행
   ```bash
   ./gradlew clean build
   ./gradlew bootRun
   ```

3. API 문서 확인
   - Swagger UI: http://localhost:8080/swagger-ui.html

## API 테스트

### 상품 목록 조회

```bash
curl -X GET "http://localhost:8080/api/v1/products?page=0&size=10"
```

### 가격 계산

```bash
curl -X POST "http://localhost:8080/api/v1/products/calculate-price" \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2,
    "couponCode": "WELCOME10"
  }'
```

## 테스트 실행

```bash
./gradlew test
```