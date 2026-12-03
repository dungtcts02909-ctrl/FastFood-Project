package com.fastfood.web.controller;

import com.fastfood.web.config.SessionUser;
import com.fastfood.web.model.User;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/** Đăng ký, đăng nhập (Customer & Admin), đăng xuất. */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ---------- Đăng ký ----------
    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(defaultValue = "") String fullName,
                           @RequestParam(defaultValue = "") String email,
                           @RequestParam(defaultValue = "") String password,
                           Model model) {
        try {
            userService.register(fullName, email, password);
            Views.success(model, "Đăng ký thành công! Bạn có thể đăng nhập.");
        } catch (BusinessException e) {
            Views.error(model, e.getMessage());
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
        }
        return "register";
    }

    // ---------- Đăng nhập Customer (và Admin nếu dùng chung form) ----------
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String email,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request, Model model) {
        Optional<User> user = checkCredentials(email, password, model);
        if (user.isEmpty()) {
            model.addAttribute("email", email);
            return "login";
        }
        startSession(request, user.get());
        return "redirect:" + (user.get().getRole().name().equals("ADMIN") ? "/admin/categories" : "/menu");
    }

    // ---------- Đăng nhập Admin ----------
    @GetMapping("/admin/login")
    public String adminLoginForm(Model model) {
        model.addAttribute("adminArea", true);
        return "login";
    }

    @PostMapping("/admin/login")
    public String adminLogin(@RequestParam(defaultValue = "") String email,
                             @RequestParam(defaultValue = "") String password,
                             HttpServletRequest request, Model model) {
        model.addAttribute("adminArea", true);
        Optional<User> user = checkCredentials(email, password, model);
        if (user.isEmpty()) {
            model.addAttribute("email", email);
            return "login";
        }
        if (!user.get().getRole().name().equals("ADMIN")) {
            Views.error(model, "Tài khoản không có quyền quản trị");
            model.addAttribute("email", email);
            return "login";
        }
        startSession(request, user.get());
        return "redirect:/admin/categories";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // ---------- helpers ----------
    private Optional<User> checkCredentials(String email, String password, Model model) {
        if (email.isBlank() || password.isBlank()) {
            Views.error(model, "Vui lòng nhập email và mật khẩu");
            return Optional.empty();
        }
        Optional<User> user = userService.authenticate(email, password);
        if (user.isEmpty()) {
            // Dùng chung 1 thông báo để không lộ email nào đã tồn tại
            Views.error(model, "Email hoặc mật khẩu không đúng");
        }
        return user;
    }

    private void startSession(HttpServletRequest request, User user) {
        request.getSession(true);
        request.changeSessionId();   // chống session fixation
        request.getSession().setAttribute(SessionUser.KEY, new SessionUser(user));
    }
}
