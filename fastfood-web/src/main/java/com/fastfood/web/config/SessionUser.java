package com.fastfood.web.config;

import com.fastfood.web.model.Role;
import com.fastfood.web.model.User;

import java.io.Serializable;

/** Thông tin người dùng lưu trong session (key "loginUser"). */
public class SessionUser implements Serializable {
    public static final String KEY = "loginUser";

    private final Long id;
    private final String email;
    private String fullName;
    private final Role role;

    public SessionUser(User u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.fullName = u.getFullName();
        this.role = u.getRole();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public Role getRole() { return role; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
