package com.flowcraft.mes.domain.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 구매 자재 입고 또는 생산 완료 실적에 따른 입고 요청 DTO
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockReceiveRequest {

    @NotNull(message = "입고 수량은 필수입니다.")
    @DecimalMin(value = "0.01", message = "입고 수량은 0보다 커야 합니다.")
    private BigDecimal quantity;

    private String referenceNo;
    private String reason;
}
