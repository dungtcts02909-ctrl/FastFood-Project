package com.fastfood.web.controller;

import com.fastfood.web.model.Product;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Guest: xem danh sách món/combo, chi tiết, tìm kiếm (thường + nâng cao). */
@Controller
public class MenuController {

    private final CatalogService catalog;

    public MenuController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping({"/", "/menu"})
    public String menu(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String minPrice,
                       @RequestParam(required = false) String maxPrice,
                       @RequestParam(required = false) Long categoryId,
                       Model model) {
        List<Product> products;
        try {
            products = catalog.search(q, minPrice, maxPrice, categoryId);
            if (products.isEmpty()) {
                Views.info(model, "Không tìm thấy món phù hợp");
            }
        } catch (BusinessException e) {
            products = List.of();
            Views.error(model, e.getMessage());
        }
        model.addAttribute("products", products);
        model.addAttribute("categories", catalog.categories());
        model.addAttribute("q", q);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("categoryId", categoryId);
        return "menu";
    }

    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        model.addAttribute("product", catalog.findProduct(id));
        return "product-detail";
    }

    @GetMapping("/combos")
    public String combos(Model model) {
        model.addAttribute("combos", catalog.allCombos());
        return "combos";
    }

    @GetMapping("/combos/{id}")
    public String comboDetail(@PathVariable Long id, Model model) {
        model.addAttribute("combo", catalog.findCombo(id));
        return "combo-detail";
    }
}
