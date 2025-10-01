package com.mottu.app.enums.client;

public enum Gender {
    MASCULINO("M"),
    FEMININO("F");

    private final String code;

    Gender(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}