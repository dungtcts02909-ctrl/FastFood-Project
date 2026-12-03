package com.fastfood.service;

import com.fastfood.model.Models.User;

import java.util.List;
import java.util.Optional;

/** Tầng Service/DAO người dùng. Trong test sẽ được Mockito giả lập. */
public interface UserService {
    Optional<User> findByEmail(String email);

    Optional<User> findById(long id);

    List<User> findAll();

    User create(User user);

    User update(User user);

    void delete(long id);
}
