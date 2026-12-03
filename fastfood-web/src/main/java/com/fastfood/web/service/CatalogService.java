package com.fastfood.web.service;

import com.fastfood.web.model.Category;
import com.fastfood.web.model.Combo;
import com.fastfood.web.model.Product;
import com.fastfood.web.repo.CategoryRepository;
import com.fastfood.web.repo.ComboRepository;
import com.fastfood.web.repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Danh mục món: loại món, món ăn, combo. */
@Service
public class CatalogService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ComboRepository combos;

    public CatalogService(CategoryRepository categories, ProductRepository products, ComboRepository combos) {
        this.categories = categories;
        this.products = products;
        this.combos = combos;
    }

    // ---------- Loại món ----------
    public List<Category> categories() {
        return categories.findAllByOrderByNameAsc();
    }

    /** Thêm (id == null) hoặc sửa. Trả về true nếu là thêm mới. */
    public boolean saveCategory(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên loại món không được để trống");
        }
        String n = name.trim();
        Optional<Category> same = categories.findByNameIgnoreCase(n);
        if (same.isPresent() && !same.get().getId().equals(id)) {
            throw new BusinessException("Loại món đã tồn tại");
        }
        Category c;
        if (id == null) {
            c = new Category();
        } else {
            c = categories.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy loại món"));
        }
        c.setName(n);
        categories.save(c);
        return id == null;
    }

    public void deleteCategory(Long id) {
        if (!categories.existsById(id)) {
            throw new NotFoundException("Không tìm thấy loại món");
        }
        if (products.existsByCategoryId(id)) {
            throw new BusinessException("Không thể xóa: loại món đang có món ăn");
        }
        categories.deleteById(id);
    }

    // ---------- Món ăn ----------
    public List<Product> allProducts() {
        return products.findByAvailableTrueOrderByIdAsc();
    }

    public Product findProduct(Long id) {
        return products.findById(id).filter(Product::isAvailable)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy món ăn"));
    }

    /** Tìm nâng cao: tên (chứa), khoảng giá, loại. Tham số null/rỗng = bỏ qua tiêu chí. */
    public List<Product> search(String name, String minPrice, String maxPrice, Long categoryId) {
        Long min = parsePrice(minPrice);
        Long max = parsePrice(maxPrice);
        if (min != null && max != null && min > max) {
            throw new BusinessException("Giá tối thiểu không được lớn hơn giá tối đa");
        }
        String kw = name == null ? "" : name.trim().toLowerCase();
        return allProducts().stream()
                .filter(p -> kw.isEmpty() || p.getName().toLowerCase().contains(kw))
                .filter(p -> min == null || p.getPrice() >= min)
                .filter(p -> max == null || p.getPrice() <= max)
                .filter(p -> categoryId == null || p.getCategory().getId().equals(categoryId))
                .toList();
    }

    // ---------- Combo ----------
    public List<Combo> allCombos() {
        return combos.findAll();
    }

    public Combo findCombo(Long id) {
        return combos.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy combo"));
    }

    public boolean saveCombo(Long id, String name, String price, String description, List<Long> productIds) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên combo không được để trống");
        }
        Long p = parsePrice(price);
        if (p == null || p <= 0) {
            throw new BusinessException("Giá combo phải là số lớn hơn 0");
        }
        if (productIds == null || productIds.isEmpty()) {
            throw new BusinessException("Combo phải có ít nhất một món");
        }
        Combo c = id == null ? new Combo() : findCombo(id);
        c.setName(name.trim());
        c.setPrice(p);
        c.setDescription(description == null ? null : description.trim());
        c.setProducts(products.findAllById(productIds));
        combos.save(c);
        return id == null;
    }

    public void deleteCombo(Long id) {
        findCombo(id);
        combos.deleteById(id);
    }

    // ---------- helpers ----------
    private Long parsePrice(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            long v = Long.parseLong(s.trim());
            if (v < 0) {
                throw new BusinessException("Giá không được âm");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new BusinessException("Giá phải là số nguyên");
        }
    }
}
