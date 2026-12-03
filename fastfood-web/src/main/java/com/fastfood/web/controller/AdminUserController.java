package com.fastfood.web.controller;

import com.fastfood.web.config.SessionUser;
import com.fastfood.web.model.Role;
import com.fastfood.web.model.User;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin: quản lý tài khoản (danh sách, thêm, sửa, xóa). */
@Controller
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/admin/users/new")
    public String newForm(Model model) {
        model.addAttribute("u", new User());
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @GetMapping("/admin/users/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("u", userService.findById(id));
        model.addAttribute("roles", Role.values());
        return "admin/user-form";
    }

    @PostMapping("/admin/users/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam(defaultValue = "") String fullName,
                       @RequestParam(defaultValue = "") String email,
                       @RequestParam(defaultValue = "") String password,
                       @RequestParam(defaultValue = "") String phone,
                       @RequestParam(defaultValue = "CUSTOMER") Role role,
                       Model model, RedirectAttributes ra) {
        try {
            userService.adminSave(id, fullName, email, password, phone, role);
            Views.flashSuccess(ra, id == null ? "Thêm tài khoản thành công" : "Cập nhật tài khoản thành công");
            return "redirect:/admin/users";
        } catch (BusinessException e) {
            User form = new User();            // hiển thị lại dữ liệu vừa nhập
            form.setId(id);
            form.setFullName(fullName);
            form.setEmail(email);
            form.setPhone(phone);
            form.setRole(role);
            model.addAttribute("u", form);
            model.addAttribute("roles", Role.values());
            Views.error(model, e.getMessage());
            return "admin/user-form";
        }
    }

    @PostMapping("/admin/users/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        SessionUser current = (SessionUser) session.getAttribute(SessionUser.KEY);
        try {
            userService.delete(current.getId(), id);
            Views.flashSuccess(ra, "Đã xóa tài khoản");
        } catch (BusinessException e) {
            Views.flashError(ra, e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
