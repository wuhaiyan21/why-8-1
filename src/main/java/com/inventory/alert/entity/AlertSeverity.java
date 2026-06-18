package com.inventory.alert.entity;

public enum AlertSeverity {
    URGENT("紧急"),
    NORMAL("一般");

    private final String description;

    AlertSeverity(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
