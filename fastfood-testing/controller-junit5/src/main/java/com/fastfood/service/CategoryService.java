package com.fastfood.service;

import com.fastfood.model.Models.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> findAll();

    Optional<Category> findById(long id);

    boolean existsByName(String name);

    Category save(Category category);

    void delete(long id);
}
