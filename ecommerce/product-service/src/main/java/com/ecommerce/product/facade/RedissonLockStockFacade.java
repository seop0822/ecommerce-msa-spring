package com.ecommerce.product.facade;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redisson 분산 락을 이용한 재고 차감 Facade
 * 
 * 트랜잭션과 락의 생명주기를 분리하기 위해 Facade를 사용합니다.
 * 락 획득 -> 트랜잭션 시작(ProductService 호출) -> 트랜잭션 종료 -> 락 해제
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonLockStockFacade {

    private final RedissonClient redissonClient;
    private final ProductService productService;

    /**
     * 재고 차감 (분산 락 적용)
     */
    public void decreaseStock(Long productId, Integer quantity) {
        String lockKey = "product:lock:" + productId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 락 획득 시도 (최대 10초 대기, 락 획득 후 5초 뒤 자동 해제)
            boolean isLocked = lock.tryLock(10, 5, TimeUnit.SECONDS);

            if (!isLocked) {
                log.info("락 획득 실패 - productId: {}", productId);
                throw new BusinessException(ErrorCode.LOCK_ACQUISITION_FAILED);
            }

            // 비즈니스 로직 실행 (트랜잭션 시작)
            productService.decreaseStock(productId, quantity);

        } catch (InterruptedException e) {
            log.error("락 획득 대기 중 인터럽트 발생 - productId: {}", productId, e);
            Thread.currentThread().interrupt(); // 인터럽트 상태 복구
            throw new BusinessException(ErrorCode.INTERNAL_ERROR);
        } finally {
            // 락 해제 (자신이 획득한 락인지 확인)
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
