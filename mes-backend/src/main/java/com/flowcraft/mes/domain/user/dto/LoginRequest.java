package com.flowcraft.mes.domain.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 로그인 요청 시 클라이언트로부터 전달받는 DTO.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "작업자 사번을 입력해 주세요.")
    private String workerId;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;
}
