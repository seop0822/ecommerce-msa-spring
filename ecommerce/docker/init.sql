-- E-commerce MSA 데이터베이스 초기화 스크립트
-- Docker 컨테이너 최초 실행 시 자동으로 실행됨

-- 각 서비스별 데이터베이스 생성
CREATE DATABASE IF NOT EXISTS user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS product_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS payment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS coupon_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 확인용 출력
SELECT 'Databases created successfully!' AS message;
SHOW DATABASES;
