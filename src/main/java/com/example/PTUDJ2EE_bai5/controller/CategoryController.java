package com.example.PTUDJ2EE_bai5.controller;

// CategoryController is now handled by AdminController at /admin/categories
// This file is kept as a redirect placeholder for backward compatibility

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/categories")
public class CategoryController {
    @GetMapping({"", "/"})
    public String redirect() {
        return "redirect:/admin/categories";
    }
}
