package com.fastfood.web.controller;

import com.fastfood.web.config.SessionUser;
import com.fastfood.web.model.User;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Hồ sơ cá nhân: Customer dùng /profile, Admin dùng /admin/profile (cùng một giao diện). */
@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"/profile", "/admin/profile"})
    public String form(HttpSession session, Model model) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.KEY);
        model.addAttribute("u", userService.findById(su.getId()));
        model.addAttribute("action", su.isAdmin() ? "/admin/profile" : "/profile");
        return "profile";
    }

    @PostMapping({"/profile", "/admin/profile"})
    public String save(@RequestParam(defaultValue = "") String fullName,
                       @RequestParam(defaultValue = "") String phone,
                       HttpSession session, Model model) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.KEY);
        model.addAttribute("action", su.isAdmin() ? "/admin/profile" : "/profile");
        User u = userService.findById(su.getId());
        try {
            u = userService.updateProfile(su.getId(), fullName, phone);
            su.setFullName(u.getFullName());
            Views.success(model, "Cập nhật hồ sơ thành công");
        } catch (BusinessException e) {
            Views.error(model, e.getMessage());
            // Giữ lại dữ liệu vừa nhập để hiển thị lại: dùng bản sao, KHÔNG sửa entity đang quản lý
            User form = new User();
            form.setEmail(u.getEmail());
            form.setFullName(fullName);
            form.setPhone(phone);
            u = form;
        }
        model.addAttribute("u", u);
        return "profile";
    }
}
