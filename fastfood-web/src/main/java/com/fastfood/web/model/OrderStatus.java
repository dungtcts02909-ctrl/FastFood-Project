package com.fastfood.web.model;

public enum OrderStatus {
    NOT_DELIVERED("Chưa giao"), DELIVERING("Đang giao"), DELIVERED("Đã giao");

    private final String label;

    OrderStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Quy tắc chuyển trạng thái: Chưa giao -> Đang giao -> Đã giao (trạng thái cuối). */
    public boolean canChangeTo(OrderStatus next) {
        return switch (this) {
            case NOT_DELIVERED -> next == DELIVERING;
            case DELIVERING -> next == DELIVERED;
            case DELIVERED -> false;
        };
    }
}
