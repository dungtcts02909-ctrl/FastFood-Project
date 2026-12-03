package com.fastfood.web.controller;

import com.fastfood.web.model.Combo;
import com.fastfood.web.model.Product;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Admin: quản lý combo (danh sách, thêm, sửa, xóa). */
@Controller
public class AdminComboController {

    private final CatalogService catalog;

    public AdminComboController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/admin/combos")
    public String list(Model model) {
        model.addAttribute("combos", catalog.allCombos());
        return "admin/combos";
    }

    @GetMapping("/admin/combos/new")
    public String newForm(Model model) {
        fillForm(model, new Combo(), new HashSet<>());
        return "admin/combo-form";
    }

    @GetMapping("/admin/combos/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Combo c = catalog.findCombo(id);
        Set<Long> selected = new HashSet<>();
        for (Product p : c.getProducts()) {
            selected.add(p.getId());
        }
        fillForm(model, c, selected);
        return "admin/combo-form";
    }

    @PostMapping("/admin/combos/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam(defaultValue = "") String name,
                       @RequestParam(defaultValue = "") String price,
                       @RequestParam(defaultValue = "") String description,
                       @RequestParam(required = false) List<Long> productIds,
                       Model model, RedirectAttributes ra) {
        try {
            boolean created = catalog.saveCombo(id, name, price, description, productIds);
            Views.flashSuccess(ra, created ? "Thêm combo thành công" : "Cập nhật combo thành công");
            return "redirect:/admin/combos";
        } catch (BusinessException e) {
            Combo form = new Combo();           // hiển thị lại dữ liệu vừa nhập
            form.setId(id);
            form.setName(name);
            form.setDescription(description);
            fillForm(model, form, productIds == null ? new HashSet<>() : new HashSet<>(productIds));
            model.addAttribute("priceText", price);
            Views.error(model, e.getMessage());
            return "admin/combo-form";
        }
    }

    @PostMapping("/admin/combos/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        catalog.deleteCombo(id);
        Views.flashSuccess(ra, "Đã xóa combo");
        return "redirect:/admin/combos";
    }

    private void fillForm(Model model, Combo combo, Set<Long> selectedIds) {
        model.addAttribute("combo", combo);
        model.addAttribute("allProducts", catalog.allProducts());
        model.addAttribute("selectedIds", selectedIds);
        if (!model.containsAttribute("priceText")) {
            model.addAttribute("priceText", combo.getId() == null ? "" : String.valueOf(combo.getPrice()));
        }
    }
}
