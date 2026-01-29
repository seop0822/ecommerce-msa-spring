package team.sparta.user.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 회원 Entity
 * 
 * ┌─────────────────────────────────────────────────────────────┐
 * │ Laravel Eloquent Model vs Spring JPA Entity 비교 │
 * ├─────────────────────────────────────────────────────────────┤
 * │ Laravel │ Spring JPA │
 * ├─────────────────────────────────────────────────────────────┤
 * │ class User extends Model │ @Entity class User │
 * │ protected $table = 'users' │ @Table(name = "users") │
 * │ protected $fillable │ 생성자 또는 Builder 사용 │
 * │ $this->id │ @Id @GeneratedValue │
 * │ $this->created_at │ @CreatedDate (Auditing) │
 * └─────────────────────────────────────────────────────────────┘
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 기본 생성자 필수
@AllArgsConstructor
@Builder
public class User {

    /**
     * @Id - 기본키 지정 (Laravel의 $primaryKey)
     * @GeneratedValue - 자동 증가 (Laravel의 $incrementing = true)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * @Column - 컬럼 속성 지정
     *         nullable = false → NOT NULL
     *         unique = true → UNIQUE 제약조건
     *         length = 100 → VARCHAR(100)
     */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 20)
    private String phone;

    /**
     * @Enumerated(EnumType.STRING) - Enum을 문자열로 저장
     * EnumType.ORDINAL (0, 1, 2...) 보다 STRING 권장!
     * DB에 "USER", "ADMIN"으로 저장됨
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserRole role = UserRole.USER;

    /**
     * 탈퇴 여부 (soft delete)
     * Laravel의 SoftDeletes 트레이트와 유사
     */
    @Builder.Default
    private boolean isActive = true;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // ===== 비즈니스 메서드 =====

    /**
     * 비밀번호 변경
     */
    public void changePassword(String newPassword) {
        this.password = newPassword;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 회원 정보 수정
     */
    public void updateProfile(String name, String phone) {
        this.name = name;
        this.phone = phone;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 회원 탈퇴 (soft delete)
     */
    public void deactivate() {
        this.isActive = false;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 관리자 권한 부여
     */
    public void grantAdminRole() {
        this.role = UserRole.ADMIN;
        this.updatedAt = LocalDateTime.now();
    }

    // ===== JPA 콜백 메서드 =====

    /**
     * @PrePersist - INSERT 전에 실행 (Laravel의 creating 이벤트)
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * @PreUpdate - UPDATE 전에 실행 (Laravel의 updating 이벤트)
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
