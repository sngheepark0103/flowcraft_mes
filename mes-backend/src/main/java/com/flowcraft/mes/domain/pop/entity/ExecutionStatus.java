package com.flowcraft.mes.domain.pop.entity;

public enum ExecutionStatus {
    READY("대기"),
    RUNNING("가동중"),
    PAUSED("일시정지"),
    DONE("완료");

    private final String description;

    ExecutionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
