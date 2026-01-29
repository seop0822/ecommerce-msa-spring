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
```

---

### 4. product_id는 왜 같이 저장하나

**스냅샷만 있으면 안 되나?**
- 상세 페이지 링크 → 상품 바뀌었으면 의미 없음 (맞는 말)
- 재주문 → "과거 상품"이 아니라 "현재 이 상품" 의미

**그래도 저장하는 진짜 이유:**
1. **통계**: "이 상품 몇 개 팔렸나" 집계
2. **리뷰 요청**: "이 상품 구매자에게 리뷰 부탁"
3. **보험**: 나중에 필요할 때 추가 어려움

---

### 5. MSA에서 FK 불가능

```sql
-- ❌ 불가능 (다른 DB)
FOREIGN KEY (product_id) REFERENCES product_db.products(id)

-- ✅ 그냥 ID만 저장
product_id BIGINT COMMENT '상품 ID (참조용, FK 아님)'
```
**이유:** order_db와 product_db는 물리적으로 다른 DB

---

### 6. 낙관적 락 (Optimistic Lock)

**문제:** 재고 1개인데 2명이 동시에 주문하면?

```sql
-- version 컬럼으로 체크
UPDATE products 
SET stock = stock - 1, version = version + 1
WHERE id = 1 AND version = 5  -- 내가 읽었을 때 버전

-- 다른 사람이 먼저 업데이트했으면 version이 6이 됨
-- → WHERE 조건 안 맞아서 업데이트 실패 → 재시도
```

**실무:** Redis 분산 락과 함께 사용

---

### 7. 비정규화 (Denormalization)

```sql
-- products 테이블
sales_count INT DEFAULT 0  -- 판매량
```

**왜?** 인기순 정렬할 때 매번 이렇게 안 하려고:
```sql
-- ❌ 느림
SELECT p.*, COUNT(oi.id) as sales
FROM products p
JOIN order_items oi ON p.id = oi.product_id
GROUP BY p.id
ORDER BY sales DESC

-- ✅ 빠름
SELECT * FROM products ORDER BY sales_count DESC
```

**트레이드오프:** 주문 완료될 때마다 +1 업데이트 필요

---

## ⚠️ 자주 하는 실수

| 실수 | 올바른 방법 |
|------|------------|
| 주문 내역에서 상품 JOIN | 스냅샷 저장 |
| is_active로 삭제 처리 | deleted_at으로 시점 기록 |
| 모든 테이블에 FK | MSA는 ID만 저장 |
| 매번 COUNT로 통계 | 비정규화로 미리 저장 |

---

## 📁 마이그레이션 파일 구조

```
서비스명/src/main/resources/db/migration/
└── V{버전}__{설명}.sql
```

버전은 1, 2, 3... 순서대로. 한번 실행된 건 수정 불가!
