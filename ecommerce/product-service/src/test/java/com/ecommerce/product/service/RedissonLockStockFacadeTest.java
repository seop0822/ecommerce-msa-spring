package com.ecommerce.product.service;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.facade.RedissonLockStockFacade;
import com.ecommerce.product.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.ecommerce.common.security.JwtAuthenticationFilter;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RedissonLockStockFacadeTest {

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private RedissonLockStockFacade redissonLockStockFacade;

    @Autowired
    private ProductRepository productRepository;

    private Long productId;

    @BeforeEach
    void setUp() {
        // 테스트용 상품 생성 (재고 100개)
        Product product = Product.builder()
                .name("Test Product")
                .price(BigDecimal.valueOf(1000))
                .stock(100)
                .build();
        productId = productRepository.save(product).getId();
    }

    @AfterEach
    void tearDown() {
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("동시에 100개의 재고 차감 요청 (Redisson 분산 락 적용) - 성공")
    void concurrentlyDecreaseStockWithRedissonLock() throws InterruptedException {
        // given
        int threadCount = 100;
        // 고정 크기의 스레드 풀 생성 (동시성을 위해 충분히 크게)
        ExecutorService executorService = Executors.newFixedThreadPool(32);
        // 모든 스레드가 끝날 때까지 대기위한 Latch
        CountDownLatch latch = new CountDownLatch(threadCount);

        // when
        for (int i = 0; i < threadCount; i++) {
            executorService.submit(() -> {
                try {
                    // 재고 1개씩 차감 시도
                    redissonLockStockFacade.decreaseStock(productId, 1);
                } finally {
                    latch.countDown();
                }
            });
        }

        // 모든 스레드가 작업을 마칠 때까지 메인 스레드 대기
        latch.await();
        executorService.shutdown();

        // then
        Product product = productRepository.findById(productId).orElseThrow();
        // 100개의 재고가 있었고 100번 차감했으므로, 남은 재고는 정확히 0이어야 함
        assertThat(product.getStock()).isEqualTo(0);
    }
}
