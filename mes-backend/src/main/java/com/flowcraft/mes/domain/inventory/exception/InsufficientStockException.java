package com.flowcraft.mes.domain.inventory.exception;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * 가용 재고가 부족하여 출고 또는 자재 불출이 불가능할 때 발생하는 도메인 예외 (HTTP 409 Conflict 매핑)
 */
@Getter
public class InsufficientStockException extends RuntimeException {

    private final BigDecimal currentQty;
    private final BigDecimal requestedQty;

    public InsufficientStockException(BigDecimal currentQty, BigDecimal requestedQty) {
        super(String.format("가용 재고가 부족합니다. 현재고=%s, 요청수량=%s", currentQty, requestedQty));
        this.currentQty = currentQty;
        this.requestedQty = requestedQty;
    }

}
