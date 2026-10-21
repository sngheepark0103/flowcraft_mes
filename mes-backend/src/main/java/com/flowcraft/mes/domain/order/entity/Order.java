package com.flowcraft.mes.domain.order.entity;

import com.flowcraft.mes.domain.item.entity.Item;
import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * [학습 포인트 - Order 엔티티]
 * 고객 발주 정보를 관리하는 수주 엔티티입니다.
 * 
 * 면접 핵심 포인트:
 * - @ManyToOne(fetch = FetchType.LAZY): 
 *   수주를 조회할 때 연관된 Item 엔티티를 즉시(EAGER) 조인하지 않고, 
 *   실제 item 객체를 사용하는 시점에 쿼리를 날리는 '지연 로딩'을 적용하여 N+1 쿼리 폭탄을 원천 차단했습니다.
 */
@Entity
@Table(name = "tb_order", indexes = {
    @Index(name = "idx_order_status_date", columnList = "order_status, due_date")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, unique = true, length = 50)
    private String orderNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "order_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal orderQty;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 30)
    private OrderStatus orderStatus;

    @Column(name = "urgency_level", nullable = false)
    private Integer urgencyLevel; // 1: 보통, 2: 긴급, 3: 최우선

    @Builder
    public Order(String orderNo, Item item, String customerName, BigDecimal orderQty,
                 LocalDate orderDate, LocalDate dueDate, Integer urgencyLevel) {
        this.orderNo = orderNo;
        this.item = item;
        this.customerName = customerName;
        this.orderQty = orderQty;
        this.orderDate = orderDate != null ? orderDate : LocalDate.now();
        this.dueDate = dueDate;
        this.orderStatus = OrderStatus.RECEIVED;
        this.urgencyLevel = urgencyLevel != null ? urgencyLevel : 1;
    }

    // 비즈니스 상태 전이 메서드
    public void startProduction() {
        this.orderStatus = OrderStatus.PRODUCING;
    }

    public void complete() {
        this.orderStatus = OrderStatus.COMPLETED;
    }

    public void ship() {
        this.orderStatus = OrderStatus.SHIPPED;
    }
}
