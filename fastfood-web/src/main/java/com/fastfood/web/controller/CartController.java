package com.fastfood.web.controller;

import com.fastfood.web.config.SessionUser;
import com.fastfood.web.model.Combo;
import com.fastfood.web.model.CustomerOrder;
import com.fastfood.web.model.PaymentMethod;
import com.fastfood.web.model.PaymentStatus;
import com.fastfood.web.model.Product;
import com.fastfood.web.service.BusinessException;
import com.fastfood.web.service.Cart;
import com.fastfood.web.service.CatalogService;
import com.fastfood.web.service.OrderService;
import com.fastfood.web.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Customer: giỏ hàng, kiểm tra đơn, thanh toán (mô phỏng). */
@Controller
public class CartController {

    private final CatalogService catalog;
    private final OrderService orderService;
    private final UserService userService;

    public CartController(CatalogService catalog, OrderService orderService, UserService userService) {
        this.catalog = catalog;
        this.orderService = orderService;
        this.userService = userService;
    }

    private Cart cartOf(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        model.addAttribute("cart", cartOf(session));
        model.addAttribute("methods", PaymentMethod.values());
        return "cart";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam String itemType, @RequestParam Long refId,
                      @RequestParam(defaultValue = "1") String quantity,
                      HttpSession session, RedirectAttributes ra) {
        int qty;
        try {
            qty = Integer.parseInt(quantity.trim());
        } catch (NumberFormatException e) {
            Views.flashError(ra, "Số lượng không hợp lệ (nhập số nguyên từ 1 đến 99)");
            return "redirect:/cart";
        }
        if (qty < 1 || qty > 99) {
            Views.flashError(ra, "Số lượng không hợp lệ (nhập số nguyên từ 1 đến 99)");
            return "redirect:/cart";
        }
        Cart cart = cartOf(session);
        if ("COMBO".equals(itemType)) {
            Combo c = catalog.findCombo(refId);
            cart.add("COMBO", c.getId(), c.getName(), c.getPrice(), qty);
        } else {
            Product p = catalog.findProduct(refId);
            cart.add("PRODUCT", p.getId(), p.getName(), p.getPrice(), qty);
        }
        Views.flashSuccess(ra, "Đã thêm vào giỏ hàng");
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam String itemType, @RequestParam Long refId,
                         HttpSession session, RedirectAttributes ra) {
        cartOf(session).remove(itemType, refId);
        Views.flashSuccess(ra, "Đã xóa khỏi giỏ hàng");
        return "redirect:/cart";
    }

    @PostMapping("/cart/checkout")
    public String checkout(@RequestParam(defaultValue = "") String address,
                           @RequestParam(required = false) PaymentMethod paymentMethod,
                           HttpSession session, RedirectAttributes ra) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.KEY);
        try {
            CustomerOrder order = orderService.place(userService.findById(su.getId()),
                    cartOf(session), address, paymentMethod);
            cartOf(session).clear();
            if (order.getPaymentStatus() == PaymentStatus.FAILED) {
                Views.flashError(ra, "Thanh toán thất bại (môi trường thử nghiệm). "
                        + "Đơn hàng được ghi nhận với trạng thái thanh toán thất bại.");
            } else {
                Views.flashSuccess(ra, "Đặt hàng thành công");
            }
            return "redirect:/orders/" + order.getId();
        } catch (BusinessException e) {
            Views.flashError(ra, e.getMessage());
            return "redirect:/cart";
        }
    }
}
