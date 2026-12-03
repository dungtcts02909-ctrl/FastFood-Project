package com.fastfood.web.controller;

import com.fastfood.web.service.ForbiddenException;
import com.fastfood.web.service.NotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/** Hiển thị trang lỗi thân thiện thay vì trang lỗi mặc định. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public String notFound(NotFoundException e, Model model, HttpServletResponse res) {
        res.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("errorTitle", "404 - Không tìm thấy");
        model.addAttribute("errorText", e.getMessage());
        return "error-page";
    }

    @ExceptionHandler(ForbiddenException.class)
    public String forbidden(ForbiddenException e, Model model, HttpServletResponse res) {
        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
        model.addAttribute("errorTitle", "403 - Không có quyền truy cập");
        model.addAttribute("errorText", e.getMessage());
        return "error-page";
    }
}
