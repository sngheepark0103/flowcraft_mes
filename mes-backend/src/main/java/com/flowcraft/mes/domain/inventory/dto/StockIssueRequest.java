package com.flowcraft.mes.domain.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 생산 현장 자재 불출 또는 완제품 출하 요청 DTO.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockIssueRequest {

    @NotNull(message = "출고 수량은 필수입니다.")
    @DecimalMin(value = "0.01", message = "출고 수량은 0보다 커야 합니다.")
    private BigDecimal quantity;

    private String referenceNo;
    private String reason;
}
