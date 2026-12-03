package com.fastfood.web.controller;

import com.fastfood.web.config.SessionUser;
import com.fastfood.web.service.ForbiddenException;
import com.fastfood.web.service.NotFoundException;
import com.fastfood.web.service.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Customer: lịch sử đơn, chi tiết hóa đơn, trạng thái đơn. */
@Controller
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public String history(HttpSession session, Model model) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.KEY);
        model.addAttribute("orders", orderService.history(su.getId()));
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model, HttpServletResponse res) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.KEY);
        try {
            model.addAttribute("order", orderService.findOwned(su.getId(), id));
            return "order-detail";
        } catch (ForbiddenException e) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);          // TC_030: không lộ đơn của người khác
            model.addAttribute("errorTitle", "403 - Không có quyền truy cập");
            model.addAttribute("errorText", e.getMessage());
            return "error-page";
        } catch (NotFoundException e) {
            res.setStatus(HttpServletResponse.SC_NOT_FOUND);
            model.addAttribute("errorTitle", "404 - Không tìm thấy");
            model.addAttribute("errorText", e.getMessage());
            return "error-page";
        }
    }
}
