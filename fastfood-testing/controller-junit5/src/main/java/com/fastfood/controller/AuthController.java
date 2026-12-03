package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Role;
import com.fastfood.model.Models.User;
import com.fastfood.service.UserService;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** Đăng ký / Đăng nhập (TC_001-005, TC_016-018, TC_031-032). */
public class AuthController {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    /** Quy tắc mật khẩu giả định: >= 8 ký tự, có chữ và số. Sửa lại theo đặc tả thật. */
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = Objects.requireNonNull(userService);
    }

    public ApiResponse<User> register(String email, String password, String fullName) {
        if (isBlank(email) || isBlank(password) || isBlank(fullName)) {
            return ApiResponse.badRequest("Vui lòng nhập đầy đủ các trường bắt buộc");
        }
        if (!EMAIL.matcher(email).matches()) {
            return ApiResponse.badRequest("Email không hợp lệ");
        }
        if (!PASSWORD.matcher(password).matches()) {
            return ApiResponse.badRequest("Mật khẩu tối thiểu 8 ký tự, gồm chữ và số");
        }
        if (userService.findByEmail(email).isPresent()) {
            return ApiResponse.conflict("Email đã được đăng ký");
        }
        User saved = userService.create(new User(0, email, password, fullName, null, Role.CUSTOMER));
        return ApiResponse.created("Đăng ký thành công", saved);
    }

    public ApiResponse<User> login(String email, String password) {
        if (isBlank(email) || isBlank(password)) {
            return ApiResponse.badRequest("Vui lòng nhập email và mật khẩu");
        }
        Optional<User> user = userService.findByEmail(email);
        // Cố ý dùng chung 1 thông báo để không lộ email nào tồn tại
        if (user.isEmpty() || !user.get().password().equals(password)) {
            return ApiResponse.unauthorized("Email hoặc mật khẩu không đúng");
        }
        return ApiResponse.ok("Đăng nhập thành công", user.get());
    }

    /** Đăng nhập khu vực quản trị: đúng tài khoản nhưng không phải ADMIN thì bị từ chối (TC_031-032). */
    public ApiResponse<User> adminLogin(String email, String password) {
        ApiResponse<User> result = login(email, password);
        if (result.isSuccess() && result.data().role() != Role.ADMIN) {
            return ApiResponse.forbidden("Tài khoản không có quyền quản trị");
        }
        return result;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
