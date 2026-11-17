package com.flowcraft.mes.domain.inventory.exception;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * 재고 변동 수량이 0 이하이거나 유효하지 않은 형식일 때 발생하는 도메인 예외 (HTTP 400 Bad Request 매핑)
 */
@Getter
public class InvalidStockQuantityException extends RuntimeException {

    private final BigDecimal invalidQty;

    public InvalidStockQuantityException(BigDecimal invalidQty) {
        super(String.format("재고 변동 수량은 0보다 큰 양수여야 합니다. (입력값: %s)", invalidQty));
        this.invalidQty = invalidQty;
    }
}
