package com.example.PTUDJ2EE_bai5.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * ControllerAdvice để cung cấp các thuộc tính chung cho tất cả cá Model
 * Giúp khắc phục lỗi của bản Thymeleaf mới khi không cho phép truy xuất trực tiếp đối tượng #request
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("requestURI")
    public String getRequestURI(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
