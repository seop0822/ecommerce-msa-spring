package team.sparta.user.domain;

/**
 * 회원 권한 Enum
 * 
 * Laravel에서는 보통 role 컬럼에 문자열로 저장하지만,
 * Spring에서는 Enum으로 타입 안전하게 관리합니다.
 * 
 * @Enumerated(EnumType.STRING)과 함께 사용하면
 *                               DB에 "USER", "ADMIN" 문자열로 저장됩니다.
 */
public enum UserRole {

    USER("일반 회원"),
    ADMIN("관리자");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
