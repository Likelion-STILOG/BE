package com.stilog.be.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank(message = "이름을 입력해 주세요.")
        @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
        String name,

        @NotBlank(message = "이메일을 입력해 주세요.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(max = 255, message = "이메일이 너무 깁니다.")
        String email,

        @NotNull(message = "비밀번호를 입력해 주세요.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9])[!-~]{8,64}$",
                message = "비밀번호는 영문, 숫자, 특수문자를 포함해 8~64자여야 합니다.")
        String password,

        @Valid
        @NotNull(message = "약관에 동의해 주세요.")
        Consents consents
) {

    public record Consents(
            @NotNull(message = "서비스 이용약관에 동의해 주세요.")
            @AssertTrue(message = "서비스 이용약관에 동의해 주세요.")
            Boolean terms,

            @NotNull(message = "개인정보 처리방침에 동의해 주세요.")
            @AssertTrue(message = "개인정보 처리방침에 동의해 주세요.")
            Boolean privacy
    ) {
    }
}
