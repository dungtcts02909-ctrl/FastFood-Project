package com.fastfood.service;

import com.fastfood.model.Models.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> findAll();

    Optional<Product> findById(long id);

    /** Các tham số có thể null = không áp dụng tiêu chí đó. */
    List<Product> search(String name, Double minPrice, Double maxPrice, Long categoryId);
}
