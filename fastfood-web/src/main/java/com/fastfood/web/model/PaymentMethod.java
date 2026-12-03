package com.fastfood.web.model;

public enum PaymentMethod {
    COD("Thanh toán khi nhận hàng"),
    SANDBOX_SUCCESS("Thanh toán thử nghiệm (thành công)"),
    SANDBOX_FAIL("Thanh toán thử nghiệm (bị từ chối)");

    private final String label;

    PaymentMethod(String label) { this.label = label; }

    public String getLabel() { return label; }
}
