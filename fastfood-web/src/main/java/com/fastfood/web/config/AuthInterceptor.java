package com.fastfood.web.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Chặn truy cập trái phép:
 *  - /admin/** (trừ /admin/login): chỉ ADMIN.
 *  - /cart/**, /orders/**, /profile/**: phải đăng nhập.
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        String path = req.getRequestURI();
        SessionUser user = (SessionUser) req.getSession().getAttribute(SessionUser.KEY);

        if (path.startsWith("/admin")) {
            if (path.equals("/admin/login")) {
                return true;
            }
            if (user == null || !user.isAdmin()) {
                res.sendRedirect("/admin/login");
                return false;
            }
            return true;
        }
        if (user == null) {
            res.sendRedirect("/login");
            return false;
        }
        return true;
    }
}
