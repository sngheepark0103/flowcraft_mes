package com.flowcraft.mes.domain.item.entity;

public enum ItemType {
    PRODUCT("완제품"),
    SEMI("반제품"),
    RAW("원자재");

    private final String description;

    ItemType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
