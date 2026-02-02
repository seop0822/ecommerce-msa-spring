package com.ecommerce.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "이메일은 필수입니다") @Email(message = "올바른 이메일 형식이 아닙니다") String email,

        @NotBlank(message = "비밀번호는 필수입니다") @Size(min = 8, max = 20, message = "비밀번호는 8~20자여야 합니다") String password,

        @NotBlank(message = "이름은 필수입니다") @Size(min = 2, max = 50, message = "이름은 2~50자여야 합니다") String name,

        @Pattern(regexp = "^01[0-9]-?\\d{3,4}-?\\d{4}$", message = "올바른 휴대폰 번호 형식이 아닙니다") String phone

) {
}
