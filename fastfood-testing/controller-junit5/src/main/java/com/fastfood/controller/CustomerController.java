package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.User;
import com.fastfood.service.UserService;

import java.util.Objects;
import java.util.regex.Pattern;

/** Cập nhật hồ sơ Customer/Admin (TC_020, 021, 033). */
public class CustomerController {

    /** SĐT giả định: 10 số, bắt đầu bằng 0. */
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");

    private final UserService userService;

    public CustomerController(UserService userService) {
        this.userService = Objects.requireNonNull(userService);
    }

    public ApiResponse<User> updateProfile(long userId, String fullName, String phone) {
        if (fullName == null || fullName.isBlank()) {
            return ApiResponse.badRequest("Họ tên không được để trống");
        }
        if (phone == null || !PHONE.matcher(phone).matches()) {
            return ApiResponse.badRequest("Số điện thoại không hợp lệ");
        }
        return userService.findById(userId).map(old -> {
            User updated = userService.update(
                    new User(old.id(), old.email(), old.password(), fullName, phone, old.role()));
            return ApiResponse.ok("Cập nhật hồ sơ thành công", updated);
        }).orElseGet(() -> ApiResponse.notFound("Không tìm thấy người dùng"));
    }
}
