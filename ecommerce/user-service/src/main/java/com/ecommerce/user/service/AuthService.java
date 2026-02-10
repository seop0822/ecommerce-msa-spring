package com.ecommerce.user.service;

import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.common.exception.ErrorCode;
import com.ecommerce.user.domain.User;
import com.ecommerce.user.dto.LoginRequest;
import com.ecommerce.user.dto.LoginResponse;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.common.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 인증 서비스
 * 
 * 로그인, 토큰 갱신 등 인증 관련 비즈니스 로직
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtTokenProvider jwtTokenProvider;

        /**
         * 로그인
         * 
         * [Laravel 비교]
         * - Laravel: Auth::attempt($credentials)
         * - Spring: 직접 비밀번호 검증 후 토큰 발급
         */
        public LoginResponse login(LoginRequest request) {
                // 1. 이메일로 사용자 조회
                User user = userRepository.findByEmailAndDeletedAtIsNull(request.email())
                                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

                // 2. 비밀번호 검증
                if (!passwordEncoder.matches(request.password(), user.getPassword())) {
                        throw new BusinessException(ErrorCode.INVALID_PASSWORD);
                }

                // 3. 토큰 발급
                String accessToken = jwtTokenProvider.createAccessToken(
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name());
                String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());

                log.info("로그인 성공: userId={}, email={}", user.getId(), user.getEmail());

                // 4. 응답 반환
                return new LoginResponse(
                                accessToken,
                                refreshToken,
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name());
        }

        /**
         * 토큰 갱신
         */
        public LoginResponse refreshToken(String refreshToken) {
                // 1. Refresh Token 유효성 검사
                if (!jwtTokenProvider.validateToken(refreshToken)) {
                        throw new BusinessException(ErrorCode.UNAUTHORIZED);
                }

                // 2. 사용자 조회
                Long userId = jwtTokenProvider.getUserId(refreshToken);
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

                // 3. 새 토큰 발급
                String newAccessToken = jwtTokenProvider.createAccessToken(
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name());
                String newRefreshToken = jwtTokenProvider.createRefreshToken(user.getId());

                return new LoginResponse(
                                newAccessToken,
                                newRefreshToken,
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name());
        }
}
