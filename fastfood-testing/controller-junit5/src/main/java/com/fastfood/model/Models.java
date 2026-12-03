package com.fastfood.model;

import java.util.List;

/**
 * Các lớp dữ liệu (model) dùng chung. Dùng record của Java 17 cho gọn.
 * >>> Khi áp dụng vào dự án thật: thay bằng Entity/DTO của nhóm bạn.
 */
public final class Models {

    private Models() {
    }

    public enum Role { CUSTOMER, ADMIN }

    /** Trạng thái đơn: Chưa giao -> Đang giao -> Đã giao (TC_048 - TC_051). */
    public enum OrderStatus { NOT_DELIVERED, DELIVERING, DELIVERED }

    public record User(long id, String email, String password, String fullName, String phone, Role role) {
    }

    public record Product(long id, String name, double price, long categoryId, String description) {
    }

    public record Category(long id, String name) {
    }

    public record OrderItem(long productId, int quantity, double unitPrice) {
        public double subtotal() {
            return quantity * unitPrice;
        }
    }

    public record Order(long id, long userId, List<OrderItem> items, OrderStatus status) {
        public double total() {
            return items.stream().mapToDouble(OrderItem::subtotal).sum();
        }
    }
}
