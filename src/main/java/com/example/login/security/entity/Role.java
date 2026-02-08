package com.example.login.security.entity;

public enum Role {
    ROLE_NORMAL("일반 사용자"),
    ROLE_DEV("개발자");

    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}