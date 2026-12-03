package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Category;
import com.fastfood.model.Models.Order;
import com.fastfood.model.Models.OrderStatus;
import com.fastfood.service.CategoryService;
import com.fastfood.service.OrderService;
import com.fastfood.service.UserService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static com.fastfood.model.Models.OrderStatus.*;

/** Quản trị: người dùng, loại món, đơn hàng (TC_034-051). */
public class AdminController {

    /**
     * Quy tắc chuyển trạng thái GIẢ ĐỊNH (TC_051): Chưa giao -> Đang giao -> Đã giao; Đã giao là trạng thái cuối.
     * >>> Đối chiếu với đặc tả thật của website rồi sửa bảng này.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            NOT_DELIVERED, Set.of(DELIVERING),
            DELIVERING, Set.of(DELIVERED),
            DELIVERED, Set.of());

    private final UserService userService;
    private final CategoryService categoryService;
    private final OrderService orderService;

    public AdminController(UserService userService, CategoryService categoryService, OrderService orderService) {
        this.userService = Objects.requireNonNull(userService);
        this.categoryService = Objects.requireNonNull(categoryService);
        this.orderService = Objects.requireNonNull(orderService);
    }

    // ---------- Người dùng ----------
    public ApiResponse<Void> deleteUser(long currentAdminId, long targetUserId) {
        if (currentAdminId == targetUserId) {
            return ApiResponse.badRequest("Không thể xóa tài khoản Admin đang sử dụng");
        }
        if (userService.findById(targetUserId).isEmpty()) {
            return ApiResponse.notFound("Không tìm thấy người dùng");
        }
        userService.delete(targetUserId);
        return ApiResponse.ok("Đã xóa người dùng", null);
    }

    // ---------- Loại món ----------
    public ApiResponse<List<Category>> listCategories() {
        return ApiResponse.ok("OK", categoryService.findAll());
    }

    public ApiResponse<Category> addCategory(String name) {
        if (name == null || name.isBlank()) {
            return ApiResponse.badRequest("Tên loại món không được để trống");
        }
        if (categoryService.existsByName(name.trim())) {
            return ApiResponse.conflict("Loại món đã tồn tại");
        }
        return ApiResponse.created("Thêm loại món thành công", categoryService.save(new Category(0, name.trim())));
    }

    public ApiResponse<Category> updateCategory(long id, String newName) {
        if (newName == null || newName.isBlank()) {
            return ApiResponse.badRequest("Tên loại món không được để trống");
        }
        if (categoryService.findById(id).isEmpty()) {
            return ApiResponse.notFound("Không tìm thấy loại món");
        }
        return ApiResponse.ok("Cập nhật thành công", categoryService.save(new Category(id, newName.trim())));
    }

    public ApiResponse<Void> deleteCategory(long id) {
        if (categoryService.findById(id).isEmpty()) {
            return ApiResponse.notFound("Không tìm thấy loại món");
        }
        categoryService.delete(id);
        return ApiResponse.ok("Đã xóa loại món", null);
    }

    // ---------- Đơn hàng ----------
    public ApiResponse<Order> updateOrderStatus(long orderId, OrderStatus newStatus) {
        Order order = orderService.findById(orderId).orElse(null);
        if (order == null) {
            return ApiResponse.notFound("Không tìm thấy đơn hàng");
        }
        if (!ALLOWED.get(order.status()).contains(newStatus)) {
            return ApiResponse.badRequest("Không thể chuyển từ " + order.status() + " sang " + newStatus);
        }
        return ApiResponse.ok("Cập nhật trạng thái thành công", orderService.updateStatus(orderId, newStatus));
    }
}
