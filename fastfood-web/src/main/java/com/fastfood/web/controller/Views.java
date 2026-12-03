package com.fastfood.web.controller;

import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Gán thông báo hiển thị (div#message) cho trang: class "success" / "error" / "info". */
final class Views {

    private Views() {
    }

    static void success(Model m, String text) { set(m, text, "success"); }

    static void error(Model m, String text) { set(m, text, "error"); }

    static void info(Model m, String text) { set(m, text, "info"); }

    private static void set(Model m, String text, String type) {
        m.addAttribute("message", text);
        m.addAttribute("messageType", type);
    }

    static void flashSuccess(RedirectAttributes ra, String text) { flash(ra, text, "success"); }

    static void flashError(RedirectAttributes ra, String text) { flash(ra, text, "error"); }

    private static void flash(RedirectAttributes ra, String text, String type) {
        ra.addFlashAttribute("message", text);
        ra.addFlashAttribute("messageType", type);
    }
}
