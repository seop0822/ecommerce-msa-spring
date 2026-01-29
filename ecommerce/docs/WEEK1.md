# 📅 1주차 - 기억해야 할 것들

## 🧠 핵심 개념

### 1. Flyway = Laravel Migration의 Spring 버전
```
Laravel: php artisan migrate
Spring:  앱 시작하면 자동 실행
```
- 파일명: `V1__create_users.sql` (V + 버전 + __ + 설명)
- `ddl-auto: validate` → JPA가 테이블 안 만듦, 검증만

---

### 2. Soft Delete는 `deleted_at`으로
```sql
-- ❌ 이전 방식
is_active BOOLEAN DEFAULT TRUE

-- ✅ 더 나은 방식
deleted_at DATETIME  -- NULL이면 활성, 값 있으면 삭제됨
```
**이유:** 삭제 **시점**을 알 수 있음

---

### 3. 스냅샷은 왜 필요한가

**문제 상황:**
```
1월: "나이키 에어맥스" 10만원 주문
3월: 상품 가격 12만원으로 인상
```

**JOIN으로 조회하면:** 주문 내역에 12만원이 뜸 (잘못됨!)
**스냅샷 저장하면:** 주문 당시 10만원 그대로 표시 ✅

```sql
-- order_items에 복사 저장
product_name VARCHAR(200)  -- 주문 당시 상품명
product_price DECIMAL(12,2) -- 주문 당시 가격
product_id BIGINT          -- 통계/리뷰용 원본 참조
```

---

### 4. MSA에서 FK 불가능

```sql
-- ❌ 불가능 (다른 DB)
FOREIGN KEY (product_id) REFERENCES product_db.products(id)

-- ✅ 그냥 ID만 저장
product_id BIGINT COMMENT '상품 ID (참조용, FK 아님)'
```
**이유:** order_db와 product_db는 물리적으로 다른 DB

---

### 5. 낙관적 락 (Optimistic Lock)

**문제:** 재고 1개인데 2명이 동시에 주문하면?

```sql
UPDATE products 
SET stock = stock - 1, version = version + 1
WHERE id = 1 AND version = 5  -- 내가 읽었을 때 버전
```
다른 사람이 먼저 업데이트했으면 version 안 맞아서 실패 → 재시도

---

### 6. 비정규화 (Denormalization)

```sql
sales_count INT DEFAULT 0  -- 판매량
```
**왜?** 인기순 정렬할 때 매번 COUNT 쿼리 안 하려고

---

## 🏢 대규모 설계 패턴 (올리브영 스타일)

### 취소/반품/환불 테이블 분리

| 테이블 | 위치 | 역할 |
|--------|------|------|
| `cancels` | order_db | 취소 프로세스 (배송 전) |
| `returns` | order_db | 반품 프로세스 (배송 후) |
| `refunds` | payment_db | 환불 금액 처리 |

**왜 분리?**
- 각 프로세스 **담당자**가 다름 (고객, 셀러, CS, 시스템)
- 각 프로세스 **단계**가 다름
- CS팀이 별도 시스템으로 관리

### 프로세스 흐름

```
[정상 주문]
주문생성 → 결제 → 배송준비 → 배송중 → 배송완료

[취소] (배송 전)
고객 요청 → cancels 생성 → 승인 → refunds 생성

[반품] (배송 후)  
고객 요청 → returns 생성 → 물건수령 → 검수 → refunds 생성
```

### 소규모 vs 대규모

| 규모 | 설계 방식 |
|------|----------|
| 스타트업/MVP | `orders.status` + `order_history` |
| 대규모 (올리브영) | `cancels` + `returns` + `refunds` 분리 |

---

## ⚠️ 자주 하는 실수

| 실수 | 올바른 방법 |
|------|------------|
| 주문 내역에서 상품 JOIN | 스냅샷 저장 |
| is_active로 삭제 처리 | deleted_at으로 시점 기록 |
| 모든 테이블에 FK | MSA는 ID만 저장 |
| 매번 COUNT로 통계 | 비정규화로 미리 저장 |
| 취소/반품 status만으로 관리 | 대규모면 테이블 분리 |

---

## 📁 마이그레이션 파일 (최종)

```
user-service/db/migration/
└── V1__create_users_table.sql

product-service/db/migration/
├── V1__create_categories_table.sql
├── V2__create_products_table.sql
└── V3__create_carts_table.sql

order-service/db/migration/
├── V1__create_coupons_table.sql
├── V2__create_orders_table.sql
├── V3__create_order_history_table.sql
└── V4__create_cancel_return_tables.sql  ← 대규모용

payment-service/db/migration/
├── V1__create_payments_table.sql
└── V2__create_refunds_table.sql
```
