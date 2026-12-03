package com.fastfood.web.controller;

import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin: quản lý loại món (CRUD). */
@Controller
public class AdminCategoryController {

    private final CatalogService catalog;

    public AdminCategoryController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/admin/categories")
    public String list(Model model) {
        model.addAttribute("categories", catalog.categories());
        return "admin/categories";
    }

    @PostMapping("/admin/categories/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam(defaultValue = "") String name, RedirectAttributes ra) {
        try {
            boolean created = catalog.saveCategory(id, name);
            Views.flashSuccess(ra, created ? "Thêm loại món thành công" : "Cập nhật loại món thành công");
        } catch (BusinessException e) {
            Views.flashError(ra, e.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            catalog.deleteCategory(id);
            Views.flashSuccess(ra, "Đã xóa loại món");
        } catch (BusinessException e) {
            Views.flashError(ra, e.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
