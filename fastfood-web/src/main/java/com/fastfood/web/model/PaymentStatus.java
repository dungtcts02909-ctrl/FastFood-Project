package com.fastfood.web.model;

public enum PaymentStatus {
    PENDING("Chờ thanh toán"), PAID("Đã thanh toán"), FAILED("Thanh toán thất bại");

    private final String label;

    PaymentStatus(String label) { this.label = label; }

    public String getLabel() { return label; }
}
