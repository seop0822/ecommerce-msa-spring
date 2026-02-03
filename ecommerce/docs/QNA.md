# ❓ 궁금했던 것들 (Q&A)

학습하면서 궁금했던 질문과 답변 정리

---

## 1. 스냅샷인데 product_id도 필요해?

**질문:** order_items에 product_name, product_price 스냅샷 있는데 product_id는 왜 저장해?

**답변:**
- 스냅샷 = 주문 내역 보여줄 때 사용 (과거 기록)
- product_id = 현재 상품 참조 (재주문, 통계, 리뷰)

| 용도 | 사용 데이터 |
|------|-----------|
| 주문 내역 표시 | 스냅샷 |
| 상품 상세 이동 | product_id |
| 재주문 | product_id |
| 통계 | product_id |

---

## 2. product_id로 가면 다른 상품이 보이는데?

**질문:** 상품이 바뀌면 스냅샷과 실제 상품 정보가 다른데 어떻게 처리해?

**답변:**
- UI에서 "현재 상품 보기"라고 명시
- 삭제된 상품이면 "판매하지 않습니다" 표시
- 재주문 시 "가격이 변경되었습니다" 알림

---

## 4. Product와 Stock 분리해야 하나?

**질문:** 재고를 별도 테이블로 분리하면 락 충돌이 줄어드나?

**답변:**
- 이론상 맞지만, MySQL은 row-level 락이라 실제로 큰 차이 없음
- 소규모~중규모는 통합으로 충분
- 대규모 + 극한 트래픽이면 분리 고려

---

## 5. 취소/반품/환불 테이블 왜 분리해?

**질문:** orders.status로 다 관리하면 안 돼?

**답변:**
| 규모 | 방식 |
|------|------|
| 스타트업 | status + order_history |
| 대규모 (올리브영) | cancels + returns + refunds 분리 |

분리 이유:
- 담당자가 다름 (고객, 셀러, CS)
- 프로세스 단계가 다름
- CS팀 별도 시스템 필요

---

## 6. MSA에서 FK 못 쓰는 이유?

**질문:** order_items.product_id에 FK 걸면 안 돼?

**답변:**
- order_db와 product_db는 **물리적으로 다른 DB**
- FK는 같은 DB 안에서만 가능
- MSA는 ID만 저장하고 API로 조회

---

## 7. MySQL 8.0 연결 오류 (Public Key Retrieval)

**질문:** MySQL 8.0에 연결하면 `Public Key Retrieval is not allowed` 에러가 나는데?

**답변:**
MySQL 8.0부터 `caching_sha2_password` 인증 방식 도입

```
클라이언트 → 서버에게 공개키 요청 → 비밀번호 암호화 → 전송
```

공개키를 네트워크로 받으면 **중간자 공격(MITM) 위험!**

### 해결 방법 비교

| 방법 | 원리 | 용도 |
|------|------|------|
| `allowPublicKeyRetrieval=true` | 위험 감수하고 공개키 받기 | 혼자 개발 |
| `useSSL=true` | 채널 암호화로 안전하게 | 운영 환경 |
| `mysql_native_password` | 구 방식 사용 (공개키 안 씀) | **팀 개발 (추천)** |

### 베스트 프랙티스 (docker-compose)

```yaml
mysql:
  command:
    - --default-authentication-plugin=mysql_native_password  # 핵심!
    - --character-set-server=utf8mb4
```

팀원 모두가 `allowPublicKeyRetrieval` 안 써도 됨!

---

## 8. 에러 로그 확인 및 디버깅하는 법

**질문:** Spring 실행 안 될 때 어떻게 에러 확인해?

**답변:**

### 로그 확인 명령어

```powershell
# Spring 상세 로그
.\gradlew.bat :user-service:bootRun --stacktrace

# 에러만 필터링
.\gradlew.bat :user-service:bootRun 2>&1 | Select-String -Pattern "Caused by|Exception"
```

### 핵심: "Caused by" 찾기

```
Caused by: com.mysql.cj.exceptions.CJCommunicationsException
...
Public Key Retrieval is not allowed
```
→ `com.mysql` = MySQL 문제, `Public Key` = 인증 문제

### 에러 메시지별 원인

| 에러 | 원인 |
|------|------|
| `Connection refused` | Docker 안 켜짐 |
| `Unknown database` | DB 없음 |
| `Access denied` | 비밀번호 틀림 |
| `Public Key Retrieval` | MySQL 8.0 인증 |

### 언제 뭘 재시작?

| 변경 | 재시작 |
|------|--------|
| `.java` 수정 | Spring만 |
| `.yml` 수정 | Spring만 |
| `docker-compose.yml` | Docker만 |
| DB 초기화 필요 | Docker (`--volumes`) |

### Docker 상태 확인

```powershell
docker ps -a                          # 컨테이너 상태
docker logs ecommerce-mysql           # MySQL 로그
docker exec ecommerce-mysql mysql -uroot -proot -e "SELECT 1"  # 접속 테스트
```

---

## 9. `ResponseEntity<ApiResponse<LoginResponse>>` 이게 뭐야?

**질문:** 이런 중첩 제네릭은 어떻게 읽어?

**답변:**
```java
ResponseEntity<ApiResponse<LoginResponse>>
      ↓            ↓           ↓
  HTTP 응답    공통 래퍼      실제 데이터
```

### 분해
```java
LoginResponse data = ...;                          // 1. 실제 데이터
ApiResponse<LoginResponse> wrapped = ApiResponse.success(data);  // 2. 래퍼로 감싸기
ResponseEntity<...> response = ResponseEntity.ok(wrapped);       // 3. HTTP 응답
```

### 제네릭 타입 추론
```java
ApiResponse.success(loginResponse)
// → T가 LoginResponse로 자동 추론
// → ApiResponse<LoginResponse> 반환
```

**Laravel과 차이:**
- Laravel: 타입 체크 없음 (`return response()->json($any)`)
- Java: 컴파일 시점에 타입 체크 (잘못된 타입이면 빌드 에러)

---

## 10. JWT 동작 원리

**질문:** JWT는 어떻게 동작해?

### JWT 구조
```
xxxxx.yyyyy.zzzzz
Header.Payload.Signature
```

| 부분 | 내용 |
|------|------|
| **Header** | 알고리즘 정보 (`HS256`) |
| **Payload** | 사용자 데이터 (userId, email, role) |
| **Signature** | 위변조 검증용 (비밀키로 서명) |

### 토큰 생성 (로그인 시)
```java
Jwts.builder()
    .subject("1")                    // userId
    .claim("email", "test@test.com")
    .claim("role", "USER")
    .signWith(secretKey)             // 비밀키로 서명
    .compact();
```

### 토큰 검증 (요청마다)
```java
Jwts.parser()
    .verifyWith(secretKey)           // 같은 비밀키로 검증
    .parseSignedClaims(token)
    .getPayload();
```

### 전체 흐름
```
로그인 → JWT 발급 → 클라이언트 저장
    ↓
다음 요청: Authorization: Bearer {token}
    ↓
JwtAuthenticationFilter가 검증
    ↓
검증 성공 → 요청 처리
```

---

## 🔖 선생님께 질문할 것

> order_items에 product_id를 저장하는 게 실무에서 일반적인가요?
> 상품이 삭제/변경됐을 때 어떻게 처리하나요?

---

*새로운 질문이 생기면 여기에 추가*
