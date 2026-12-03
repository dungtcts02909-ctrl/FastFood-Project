package com.fastfood.web.config;

import com.fastfood.web.model.*;
import com.fastfood.web.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Nạp dữ liệu mẫu mỗi lần khởi động (CSDL H2 trong bộ nhớ, tắt app là mất).
 * Tài khoản test: admin@fastfood.test / Admin@123 ; customer@fastfood.test và customer2@fastfood.test / Customer@123
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ComboRepository combos;
    private final OrderRepository orders;
    private final PasswordEncoder encoder;

    public DataInitializer(UserRepository users, CategoryRepository categories, ProductRepository products,
                           ComboRepository combos, OrderRepository orders, PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.combos = combos;
        this.orders = orders;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        users.save(user("Admin", "admin@fastfood.test", "Admin@123", "0900000001", Role.ADMIN));
        User c1 = users.save(user("Khách Hàng Một", "customer@fastfood.test", "Customer@123", "0900000002", Role.CUSTOMER));
        User c2 = users.save(user("Khách Hàng Hai", "customer2@fastfood.test", "Customer@123", "0900000003", Role.CUSTOMER));

        Category burger = cat("Burger");
        Category chicken = cat("Gà rán");
        Category pizza = cat("Pizza");
        Category drink = cat("Đồ uống");
        Category side = cat("Món phụ");

        Product b1 = prod("Burger bò phô mai", 45000, burger, "Bò nướng, phô mai cheddar, rau tươi");
        Product b2 = prod("Burger gà giòn", 39000, burger, "Gà chiên giòn, sốt mayonnaise");
        Product g1 = prod("Gà rán 2 miếng", 59000, chicken, "2 miếng gà rán giòn cay");
        Product g2 = prod("Gà rán 6 miếng", 159000, chicken, "6 miếng gà rán, phù hợp 2-3 người");
        Product p1 = prod("Pizza hải sản", 120000, pizza, "Pizza size M, tôm mực phô mai");
        Product p2 = prod("Pizza xúc xích", 99000, pizza, "Pizza size M, xúc xích Ý");
        Product d1 = prod("Coca-Cola", 15000, drink, "Lon 330ml");
        Product d2 = prod("Trà đào", 25000, drink, "Ly lớn, kèm đào miếng");
        Product s1 = prod("Khoai tây chiên", 29000, side, "Phần vừa, kèm sốt cà");
        Product s2 = prod("Salad trộn", 35000, side, "Rau củ tươi, sốt mè rang");

        combo("Combo Burger", 89000, "1 burger bò + khoai tây chiên + 1 nước", List.of(b1, s1, d1));
        combo("Combo Gà Vui Vẻ", 179000, "Gà rán 6 miếng + 2 nước", List.of(g2, d1, d2));
        combo("Combo Gia Đình", 299000, "Pizza + gà rán + khoai + 2 nước", List.of(p1, g1, s1, d1, d2));

        // Đơn mẫu: customer có 2 đơn (Đã giao, Chưa giao) + 1 đơn Đang giao; customer2 có 1 đơn riêng
        order(c1, OrderStatus.DELIVERED, PaymentStatus.PAID, PaymentMethod.SANDBOX_SUCCESS, "12 Nguyễn Huệ, Q1", item(b1, 2), item(d1, 2));
        order(c1, OrderStatus.NOT_DELIVERED, PaymentStatus.PENDING, PaymentMethod.COD, "12 Nguyễn Huệ, Q1", item(p1, 1));
        order(c1, OrderStatus.DELIVERING, PaymentStatus.PENDING, PaymentMethod.COD, "12 Nguyễn Huệ, Q1", item(g1, 1), item(s1, 1));
        order(c2, OrderStatus.NOT_DELIVERED, PaymentStatus.PENDING, PaymentMethod.COD, "99 Lê Lợi, Q3", item(g2, 1));
    }

    private User user(String name, String email, String pass, String phone, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(pass));
        u.setPhone(phone);
        u.setRole(role);
        return u;
    }

    private Category cat(String name) {
        Category c = new Category();
        c.setName(name);
        return categories.save(c);
    }

    private Product prod(String name, long price, Category category, String desc) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        p.setCategory(category);
        p.setDescription(desc);
        return products.save(p);
    }

    private void combo(String name, long price, String desc, List<Product> items) {
        Combo c = new Combo();
        c.setName(name);
        c.setPrice(price);
        c.setDescription(desc);
        c.setProducts(new java.util.ArrayList<>(items));
        combos.save(c);
    }

    private OrderItem item(Product p, int qty) {
        OrderItem it = new OrderItem();
        it.setItemType("PRODUCT");
        it.setRefId(p.getId());
        it.setName(p.getName());
        it.setUnitPrice(p.getPrice());
        it.setQuantity(qty);
        return it;
    }

    private void order(User u, OrderStatus st, PaymentStatus ps, PaymentMethod pm, String addr, OrderItem... its) {
        CustomerOrder o = new CustomerOrder();
        o.setUser(u);
        o.setStatus(st);
        o.setPaymentStatus(ps);
        o.setPaymentMethod(pm);
        o.setAddress(addr);
        for (OrderItem it : its) {
            o.addItem(it);
        }
        orders.save(o);
    }
}
