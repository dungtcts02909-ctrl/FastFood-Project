package com.fastfood.web.service;

import com.fastfood.web.model.Role;
import com.fastfood.web.model.User;
import com.fastfood.web.repo.OrderRepository;
import com.fastfood.web.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/** Nghiệp vụ người dùng: đăng ký, đăng nhập, hồ sơ, quản trị tài khoản. */
@Service
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");

    private final UserRepository users;
    private final OrderRepository orders;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, OrderRepository orders, PasswordEncoder encoder) {
        this.users = users;
        this.orders = orders;
        this.encoder = encoder;
    }

    // ---------- Guest ----------
    public User register(String fullName, String email, String password) {
        if (isBlank(fullName) || isBlank(email) || isBlank(password)) {
            throw new BusinessException("Vui lòng nhập các trường bắt buộc");
        }
        String mail = email.trim();
        validateEmail(mail);
        validatePassword(password);
        if (users.existsByEmailIgnoreCase(mail)) {
            throw new BusinessException("Email đã được đăng ký");
        }
        return users.save(build(new User(), fullName, mail, password, null, Role.CUSTOMER));
    }

    public Optional<User> authenticate(String email, String password) {
        return users.findByEmailIgnoreCase(email.trim())
                .filter(u -> encoder.matches(password, u.getPasswordHash()));
    }

    // ---------- Hồ sơ ----------
    public User updateProfile(Long userId, String fullName, String phone) {
        if (isBlank(fullName)) {
            throw new BusinessException("Họ tên không được để trống");
        }
        if (!isBlank(phone) && !PHONE.matcher(phone.trim()).matches()) {
            throw new BusinessException("Số điện thoại không hợp lệ (10 số, bắt đầu bằng 0)");
        }
        User u = users.findById(userId).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng"));
        u.setFullName(fullName.trim());
        u.setPhone(isBlank(phone) ? null : phone.trim());
        return users.save(u);
    }

    public User findById(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng"));
    }

    // ---------- Admin ----------
    public List<User> findAll() {
        return users.findAll();
    }

    /** Thêm (id == null) hoặc sửa tài khoản. Khi sửa, để trống mật khẩu = giữ mật khẩu cũ. */
    public User adminSave(Long id, String fullName, String email, String password, String phone, Role role) {
        if (isBlank(fullName) || isBlank(email)) {
            throw new BusinessException("Vui lòng nhập các trường bắt buộc");
        }
        String mail = email.trim();
        validateEmail(mail);
        if (!isBlank(phone) && !PHONE.matcher(phone.trim()).matches()) {
            throw new BusinessException("Số điện thoại không hợp lệ (10 số, bắt đầu bằng 0)");
        }
        Optional<User> sameEmail = users.findByEmailIgnoreCase(mail);
        if (sameEmail.isPresent() && !sameEmail.get().getId().equals(id)) {
            throw new BusinessException("Email đã được sử dụng");
        }
        User u;
        if (id == null) {
            if (isBlank(password)) {
                throw new BusinessException("Vui lòng nhập mật khẩu");
            }
            u = new User();
        } else {
            u = findById(id);
        }
        if (!isBlank(password)) {
            validatePassword(password);
        }
        return users.save(build(u, fullName, mail, password, phone, role == null ? Role.CUSTOMER : role));
    }

    public void delete(Long currentAdminId, Long targetId) {
        if (currentAdminId.equals(targetId)) {
            throw new BusinessException("Không thể xóa tài khoản Admin đang sử dụng");
        }
        findById(targetId);
        if (orders.existsByUserId(targetId)) {
            throw new BusinessException("Không thể xóa người dùng đã có đơn hàng");
        }
        users.deleteById(targetId);
    }

    // ---------- helpers ----------
    private User build(User u, String fullName, String email, String password, String phone, Role role) {
        u.setFullName(fullName.trim());
        u.setEmail(email);
        if (!isBlank(password)) {
            u.setPasswordHash(encoder.encode(password));
        }
        u.setPhone(isBlank(phone) ? null : phone.trim());
        u.setRole(role);
        return u;
    }

    private void validateEmail(String email) {
        if (!EMAIL.matcher(email).matches()) {
            throw new BusinessException("Email không hợp lệ");
        }
    }

    private void validatePassword(String password) {
        if (!PASSWORD.matcher(password).matches()) {
            throw new BusinessException("Mật khẩu tối thiểu 8 ký tự, gồm chữ và số");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
