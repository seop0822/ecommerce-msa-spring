# 📋 E-commerce MSA 프로젝트 4주 계획

> **총 가용 시간**: 52시간 (월~목 2시간 × 4 + 토 5시간 = 주 13시간 × 4주)  
> **특별 집중**: 주문(Order) 기능 - 트랜잭션 심화

---

## 🗓️ 1주차: 기반 구축 및 회원 서비스 (13시간)

### 월요일 (2시간) - 프로젝트 구조 설정
- [x] 멀티모듈 Gradle 프로젝트 구조 생성
- [x] settings.gradle에 5개 모듈 정의
- [x] 루트 build.gradle 설정 (공통 의존성)
- [x] 각 서비스 모듈 생성 (common, user, product, order, payment)
- [x] application.yml 설정 (MySQL + Redis)
- [x] docker-compose.yml 생성 (개발 환경)

### 화요일 (2시간) - Entity & Repository
- [x] User Entity 생성 (`@Entity`, `@Table`)
- [x] UserRole Enum 생성 (USER, ADMIN)
- [x] UserRepository 인터페이스 생성
- [x] JPA 기본 어노테이션 학습 (`@Id`, `@Column`, `@Enumerated`)

### 수요일 (2시간) - Service & DTO
- [x] RegisterRequest DTO 생성
- [x] LoginRequest DTO 생성
- [x] UserResponse DTO 생성
- [x] UserService 구현 (회원가입, 조회)
- [x] PasswordEncoder 설정

### 목요일 (2시간) - Controller & Validation
- [x] UserController 구현
- [x] @Valid 검증 적용
- [x] GlobalExceptionHandler 구현
- [x] API 테스트 (Postman/REST Client)

### 토요일 (5시간) - JWT & Security
- [x] Spring Security 설정
- [x] JwtTokenProvider 구현
- [x] JwtAuthenticationFilter 구현
- [x] 로그인 API 구현
- [x] 토큰 검증 테스트조회/수정 API
- [ ] 전체 통합 테스트

---

## 🗓️ 2주차: 상품 서비스 & 주문 기초 (13시간)

### 월요일 (2시간) - 상품 Entity
- [x] Product Entity 생성
- [x] ProductStatus Enum (ACTIVE, INACTIVE)
- [x] Category Entity 생성
- [x] ProductRepository 구현

### 화요일 (2시간) - 상품 CRUD
- [x] ProductService 구현
- [x] ProductController 구현
- [x] 상품 등록 (Admin 전용)
- [x] 상품 목록/상세 조회
- [ ] 상품 검색 (QueryDSL 사용)

### 수요일 (2시간) - 장바구니
- [x] Cart Entity 생성
- [x] CartItem Entity 생성
- [x] CartRepository 및 기본 CRUD 구현
- [x] CartService 구현
- [x] CartController 구현
- [x] 장바구니 API 테스트 (cart-api.http)

### 목요일 (2시간) - ⭐ 주문 Entity 설계
- [x] Order Entity 생성
- [x] OrderItem Entity 생성
- [x] OrderStatus Enum 정의 (9개 상태)
- [x] ShippingInfo Embeddable 생성

### 토요일 (5시간) - 주문 기본 로직
- [x] OrderRepository 구현
- [x] OrderService 기본 구현
- [x] 주문 생성 API (단순 버전)
- [x] 주문 조회 API
- [x] 주문 상태 변경 로직 (취소 신청만 구현)

---

## 🗓️ 3주차: ⭐ 주문 핵심 로직 심화 (13시간)

### 월요일 (2시간) - 트랜잭션 관리
- [x] @Transactional 전파 옵션 학습
- [x] 주문 생성 트랜잭션 구현
- [x] 롤백 시나리오 테스트

### 화요일 (2시간) - ⭐ 동시성 제어
- [x] 비관적 락 (PESSIMISTIC_WRITE) 구현
- [x] 낙관적 락 (@Version) 구현
- [x] Redis 분산 락 구현
- [x] 동시성 테스트

### 수요일 (2시간) - 쿠폰 시스템
- [x] Coupon Entity 생성
- [x] CouponType Enum (FIXED, PERCENTAGE)
- [x] UserCoupon Entity 생성
- [x] 쿠폰 적용 로직 구현

### 목요일 (2시간) - 주문 상태 관리
- [x] State Pattern 적용
- [x] 상태 전이 규칙 구현
- [x] OrderHistory Entity (이력 관리)
- [x] 주문 취소 로직

### 토요일 (5시간) - 주문 심화 완성
- [x] 부분 취소/환불 로직 (보상 트랜잭션 포함)
- [ ] 주문 검색 (QueryDSL)
- [ ] 주문 통계 API
- [ ] 전체 통합 테스트

---

## 🗓️ 4주차: 결제, 배포, 모니터링 (13시간)

### 월요일 (2시간) - 결제 서비스
- [ ] Payment Entity 생성
- [ ] PaymentStatus Enum
- [ ] Mock PG 클라이언트 구현
- [ ] 결제 생성 API

### 화요일 (2시간) - 결제 취소/환불
- [ ] 결제 취소 API
- [ ] 환불 처리 로직
- [ ] 재고 복구 로직
- [ ] 트랜잭션 보상 패턴

### 수요일 (2시간) - Docker 배포
- [ ] 각 서비스 Dockerfile 작성
- [ ] docker-compose.yml 확장
- [ ] 네트워크 설정
- [ ] 전체 서비스 컨테이너화

### 목요일 (2시간) - 모니터링
- [ ] Actuator 설정
- [ ] Prometheus 연동
- [ ] Grafana 대시보드 설정
- [ ] 알림 설정

### 토요일 (5시간) - SLA/SLO & 마무리
- [ ] SLA/SLI/SLO 문서 작성
- [ ] 장애 대응 프로세스 정의
- [ ] 최종 테스트
- [ ] PR 작성 및 제출

---

## 📊 진행률

| 주차 | 진행률 | 상태 |
|------|--------|------|
| 1주차 | 🟩🟩🟩🟩🟩 (100%) | 완료 |
| 2주차 | 🟩🟩🟩🟩🟩 (100%) | 완료 |
| 3주차 | 🟩🟩🟩🟩⬜ (80%) | 진행중 |
| 4주차 | ⬜⬜⬜⬜⬜ (0%) | 대기 |

---

## 📁 프로젝트 구조

```
ecommerce/
├── common/              # 공통 모듈
├── user-service/        # 회원 (포트: 8081)
├── product-service/     # 상품 (포트: 8082)
├── order-service/       # ⭐ 주문 (포트: 8083)
├── payment-service/     # 결제 (포트: 8084)
├── docker-compose.yml   # 개발 환경
└── docker/
    └── init.sql         # DB 초기화
```

---

## 🔗 참고

- [implementation_plan.md](./docs/implementation_plan.md) - 상세 구현 가이드
- [README.md](./README.md) - 프로젝트 요구사항
