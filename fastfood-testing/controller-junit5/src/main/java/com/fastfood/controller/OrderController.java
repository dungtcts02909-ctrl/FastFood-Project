package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Order;
import com.fastfood.model.Models.OrderItem;
import com.fastfood.model.Models.Product;
import com.fastfood.service.OrderService;
import com.fastfood.service.ProductService;

import java.util.List;
import java.util.Objects;

/** Đặt món, xem lịch sử / chi tiết đơn của Customer (TC_022-024, 027-030). */
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = Objects.requireNonNull(orderService);
        this.productService = Objects.requireNonNull(productService);
    }

    public ApiResponse<Order> placeOrder(long userId, long productId, int quantity) {
        if (quantity <= 0) {
            return ApiResponse.badRequest("Số lượng phải lớn hơn 0");
        }
        Product product = productService.findById(productId).orElse(null);
        if (product == null) {
            return ApiResponse.notFound("Món ăn không tồn tại hoặc đã ngừng bán");
        }
        Order order = orderService.create(userId,
                List.of(new OrderItem(product.id(), quantity, product.price())));
        return ApiResponse.created("Đặt món thành công", order);
    }

    /** TC_024: tổng tiền = tổng (số lượng x đơn giá) của các dòng trong giỏ. */
    public ApiResponse<Double> calculateTotal(List<OrderItem> cart) {
        if (cart == null || cart.isEmpty()) {
            return ApiResponse.badRequest("Giỏ hàng trống");
        }
        double total = cart.stream().mapToDouble(OrderItem::subtotal).sum();
        return ApiResponse.ok("OK", total);
    }

    public ApiResponse<List<Order>> history(long userId) {
        return ApiResponse.ok("OK", orderService.findByUser(userId));
    }

    /** TC_028-030: chỉ chủ đơn mới được xem chi tiết. */
    public ApiResponse<Order> detail(long userId, long orderId) {
        return orderService.findById(orderId).map(order ->
                order.userId() == userId
                        ? ApiResponse.ok("OK", order)
                        : ApiResponse.<Order>forbidden("Bạn không có quyền xem đơn hàng này")
        ).orElseGet(() -> ApiResponse.notFound("Không tìm thấy đơn hàng"));
    }
}
