package team.sparta.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import team.sparta.user.domain.User;

import java.util.Optional;

/**
 * 회원 Repository
 * 
 * ┌─────────────────────────────────────────────────────────────┐
 * │ Laravel Eloquent vs Spring Data JPA Repository 비교 │
 * ├─────────────────────────────────────────────────────────────┤
 * │ Laravel │ Spring Data JPA │
 * ├─────────────────────────────────────────────────────────────┤
 * │ User::find($id) │ userRepository.findById(id) │
 * │ User::all() │ userRepository.findAll() │
 * │ User::where('email', $e) │ userRepository.findByEmail(e) │
 * │ $user->save() │ userRepository.save(user) │
 * │ $user->delete() │ userRepository.delete(user) │
 * │ User::create($data) │ userRepository.save(new User()) │
 * └─────────────────────────────────────────────────────────────┘
 * 
 * JpaRepository를 상속하면 기본 CRUD 메서드가 자동 제공됩니다!
 * - save(), findById(), findAll(), delete(), count() 등
 * 
 * 메서드 이름 규칙으로 쿼리 자동 생성:
 * - findByEmail → SELECT * FROM users WHERE email = ?
 * - findByNameContaining → SELECT * FROM users WHERE name LIKE '%?%'
 * - findByRoleAndIsActive → SELECT * FROM users WHERE role = ? AND is_active =
 * ?
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 이메일로 회원 조회
     * 메서드 이름만으로 쿼리 자동 생성!
     * 
     * 생성되는 쿼리: SELECT * FROM users WHERE email = ?
     */
    Optional<User> findByEmail(String email);

    /**
     * 이메일 존재 여부 확인
     * 
     * 생성되는 쿼리: SELECT COUNT(*) > 0 FROM users WHERE email = ?
     */
    boolean existsByEmail(String email);

    /**
     * 활성 회원만 이메일로 조회
     * 
     * 생성되는 쿼리: SELECT * FROM users WHERE email = ? AND is_active = true
     */
    Optional<User> findByEmailAndIsActiveTrue(String email);
}
