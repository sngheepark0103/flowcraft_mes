package com.flowcraft.mes.domain.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 정기/수시 재고 실사 차이 조정 요청 DTO.
 *
 * <p>제조 회계 원칙:</p>
 * <ul>
 *     <li>목표 수량은 0 이상이어야 한다 (0은 재고 전량 소진.폐기 인정, 음수는 엄격 차단).</li>
 *     <li>감사 추적을 위해 실사 사유(Reason)는 필수값으로 강제한다.</li>
 * </ul>
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class StockAdjustRequest {

    @NotNull(message = "실사 목표 수량은 필수입니다.")
    @DecimalMin(value = "0.0", inclusive = true, message = "실사 목표 수량은 0 이상이어야 합니다.")
    private BigDecimal targetQty;

    @NotBlank(message = "재고 실사 조정 사유는 필수입니다.")
    private String reason;
}
