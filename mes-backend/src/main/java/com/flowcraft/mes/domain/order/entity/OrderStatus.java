package com.flowcraft.mes.domain.order.entity;

public enum OrderStatus {
    RECEIVED("수주접수"),
    PLANNED("생산계획"),
    PRODUCING("생산중"),
    COMPLETED("생산완료"),
    SHIPPED("출하완료"),
    CANCELLED("취소됨");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
