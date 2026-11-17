package com.flowcraft.mes.global.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.flowcraft.mes.domain.inventory.exception.InsufficientStockException;
import com.flowcraft.mes.domain.inventory.exception.InvalidStockQuantityException;
import com.flowcraft.mes.domain.inventory.exception.InventoryNotFoundException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/**
 * 전역 REST API 예외 처리기 (컨트롤러의 try-catch를 완전히 대체하여 표준 응답 보장).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * DTO 유효성 검증(@Valid) 실패 예외 처리 (400 Bad Request)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String errorMessage = (fieldError != null) ? fieldError.getDefaultMessage() : "입력값이 올바르지 않습니다.";
        log.warn("입력값 검증 실패: {}", errorMessage);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), errorMessage));
    }

    /**
     * Spring Security 자격 증명 실패 (비번 불일치, 계정 없음 등) 401 Unauthorized
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException e) {
        log.warn("인증 실패 - 자격 증명 오류: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "사번 또는 비밀번호가 일치하지 않습니다."));
    }

    /**
     * 계정 잠금(Locked) 상태 예외 처리 (423 Locked)
     */
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiResponse<Void>> handleLocked(LockedException e) {
        log.warn("인증 실패 - 계정 잠김: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.LOCKED)
                .body(ApiResponse.error(HttpStatus.LOCKED.value(), "계정이 잠겼습니다. 시스템 관리자에게 문의하세요."));
    }

    /**
     * 비활성화(Disabled) 상태 예외 처리 (403 Forbidden)
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<Void>> handleDisabled(DisabledException e) {
        log.warn("인증 실패 - 비활성 계정: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(HttpStatus.FORBIDDEN.value(), "비활성화된 계정입니다. 관리자 승인이 필요합니다."));
    }

    /**
     * 기타 모든 시큐리티 인증 예외 401
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthException(AuthenticationException e) {
        log.warn("인증 예외 발생: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error(HttpStatus.UNAUTHORIZED.value(), "인증에 실패하였습니다."));
    }

    /**
     * 메서드 시큐리티(@PreAuthorize) 인가(권한) 거부 예외 처리 (403 Forbidden)
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("인가 실패 - 접근 권한 없음: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(HttpStatus.FORBIDDEN.value(), "해당 리소스에 접근할 수 있는 권한이 없습니다."));
    }

    /**
     * 재고 원장 미존재 예외 처리 (404 Not Found)
     */
    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleInventoryNotFoundException(InventoryNotFoundException e) {
        log.warn("재고 원장 조회 실패: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(HttpStatus.NOT_FOUND.value(), e.getMessage()));
    }

    /**
     * 가용 재고 부족 예외 처리 (409 Conflict)
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiResponse<Void>> handleInsufficientStockException(InsufficientStockException e) {
        log.warn("재고 출고 차감 실패: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(HttpStatus.CONFLICT.value(), e.getMessage()));
    }

    /**
     * 동시 출고 시 JPA 낙관적 락 충돌 예외 처리 (409 Conflict)
     * - 다른 작업자가 먼저 재고를 갱신한 경우 충돌 감지 및 롤백
     */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> handleObjectOptimisticLockingFailure(ObjectOptimisticLockingFailureException e) {
        log.warn("재고 동시 수정 충돌 감지 (낙관적 락): {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(HttpStatus.CONFLICT.value(), "다른 작업자에 의해 재고가 먼저 변경되었습니다. " +
                        "최신 재고를 다시 조회한 후 시도해 주세요."));
    }

    /**
     * 재고 변동 수량 형식 오류 (400 Bad Request)
     */
    @ExceptionHandler(InvalidStockQuantityException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidStockQuantityException(InvalidStockQuantityException e) {
        log.warn("재고 수량 유효성 검증 실패: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
    }

    /**
     * DB 연결 끊김 등 예상치 못한 시스템 장애 (500 Internal Server Error)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(Exception e) {
        log.error("서버 내부 시스템 장애 발생: ", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "서버 내부 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."));
    }
}
