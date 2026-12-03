package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Product;
import com.fastfood.service.ProductService;

import java.util.List;
import java.util.Objects;

/** Xem / tìm món ăn cho Guest (TC_006, 008, 010-015). */
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = Objects.requireNonNull(productService);
    }

    public ApiResponse<List<Product>> list() {
        return ApiResponse.ok("OK", productService.findAll());
    }

    public ApiResponse<Product> detail(long id) {
        return productService.findById(id)
                .map(p -> ApiResponse.ok("OK", p))
                .orElseGet(() -> ApiResponse.notFound("Không tìm thấy món ăn"));
    }

    public ApiResponse<List<Product>> search(String keyword) {
        return advancedSearch(keyword, null, null, null);
    }

    public ApiResponse<List<Product>> advancedSearch(String name, Double min, Double max, Long categoryId) {
        if (min != null && max != null && min > max) {
            return ApiResponse.badRequest("Giá tối thiểu không được lớn hơn giá tối đa");
        }
        if ((min != null && min < 0) || (max != null && max < 0)) {
            return ApiResponse.badRequest("Giá không được âm");
        }
        List<Product> result = productService.search(name, min, max, categoryId);
        String msg = result.isEmpty() ? "Không tìm thấy món phù hợp" : "OK";
        return ApiResponse.ok(msg, result);
    }
}
