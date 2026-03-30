package com.example.PTUDJ2EE_bai5.controller;

import com.example.PTUDJ2EE_bai5.model.Order;
import com.example.PTUDJ2EE_bai5.service.CartService;
import com.example.PTUDJ2EE_bai5.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Câu 7: Đặt hàng (Checkout)
 */
@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    /**
     * POST /order/checkout - Thực hiện đặt hàng
     */
    @PostMapping("/checkout")
    public String checkout(HttpSession session,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        if (cartService.getCart(session).isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng trống! Vui lòng thêm sản phẩm.");
            return "redirect:/cart";
        }

        // Validate stock
        String stockError = orderService.validateStock(session);
        if (stockError != null) {
            redirectAttributes.addFlashAttribute("error", stockError);
            return "redirect:/cart";
        }

        Order order = orderService.checkout(session, userDetails.getUsername());
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Đặt hàng thất bại! Vui lòng thử lại.");
            return "redirect:/cart";
        }

        return "redirect:/order/success/" + order.getId();
    }

    /**
     * GET /order/success/{id} - Trang xác nhận đặt hàng thành công
     */
    @GetMapping("/success/{id}")
    public String orderSuccess(@PathVariable("id") Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return "redirect:/";
        }
        model.addAttribute("order", order);
        return "order/success";
    }

    /**
     * GET /order/history - Lịch sử đơn hàng của user
     */
    @GetMapping("/history")
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("orders", orderService.getOrdersByAccount(userDetails.getUsername()));
        return "order/history";
    }
}
