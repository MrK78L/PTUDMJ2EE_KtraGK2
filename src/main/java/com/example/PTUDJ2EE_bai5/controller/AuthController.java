package com.example.PTUDJ2EE_bai5.controller;

import com.example.PTUDJ2EE_bai5.service.AccountService;
import com.example.PTUDJ2EE_bai5.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private ProductService productService;

    @Autowired
    private AccountService accountService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("featuredProducts", productService.getFeaturedProducts());
        return "home";
    }

    // ──────────────────────────────────
    // ĐĂNG KÝ
    // ──────────────────────────────────

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {

        // Validate
        if (username == null || username.trim().length() < 3) {
            redirectAttributes.addFlashAttribute("error", "Tên đăng nhập phải có ít nhất 3 ký tự!");
            return "redirect:/register";
        }
        if (password == null || password.length() < 4) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu phải có ít nhất 4 ký tự!");
            return "redirect:/register";
        }
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "redirect:/register";
        }
        if (accountService.existsByUsername(username.trim())) {
            redirectAttributes.addFlashAttribute("error", "Tên đăng nhập \"" + username + "\" đã tồn tại!");
            return "redirect:/register";
        }

        accountService.registerUser(username.trim(), password);
        redirectAttributes.addFlashAttribute("success",
                "Đăng ký thành công! Vui lòng đăng nhập với tài khoản: " + username);
        return "redirect:/login";
    }
}
