package com.example.PTUDJ2EE_bai5.controller;

import com.example.PTUDJ2EE_bai5.model.CartItem;
import com.example.PTUDJ2EE_bai5.model.Product;
import com.example.PTUDJ2EE_bai5.service.CartService;
import com.example.PTUDJ2EE_bai5.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Câu 5 + 6: Giỏ hàng - chỉ cho phép người đã đăng nhập
 */
@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    /**
     * Thêm vào giỏ hàng (POST)
     */
    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId,
                            @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(productId);
        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "Sản phẩm không tồn tại!");
            return "redirect:/products";
        }

        if (quantity < 1) quantity = 1;

        // Kiểm tra tồn kho
        int stock = product.getStock() != null ? product.getStock() : 0;
        if (stock <= 0) {
            redirectAttributes.addFlashAttribute("error",
                "\"" + product.getName() + "\" đã hết hàng!");
            return "redirect:/products";
        }

        // Kiểm tra số lượng trong giỏ + số lượng mới thêm
        int currentQtyInCart = cartService.getQuantityInCart(session, productId);
        if (currentQtyInCart + quantity > stock) {
            int canAdd = stock - currentQtyInCart;
            if (canAdd <= 0) {
                redirectAttributes.addFlashAttribute("error",
                    "\"" + product.getName() + "\" đã đạt giới hạn tồn kho (" + stock + " cái)!");
            } else {
                cartService.addToCart(session, product, canAdd);
                redirectAttributes.addFlashAttribute("success",
                    "Đã thêm " + canAdd + " \"" + product.getName()
                    + "\" (tối đa có thể thêm).");
            }
            return "redirect:/products";
        }

        cartService.addToCart(session, product, quantity);
        redirectAttributes.addFlashAttribute("success",
            "Đã thêm \"" + product.getName() + "\" vào giỏ hàng!");
        return "redirect:/products";
    }

    /**
     * Xem giỏ hàng (GET)
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cartItems = cartService.getCart(session);
        double totalAmount = cartService.getTotalAmount(session);
        int cartCount = cartService.getCartCount(session);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("cartCount", cartCount);

        return "cart/cart";
    }

    /**
     * Xóa 1 sản phẩm khỏi giỏ
     */
    @PostMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable("productId") Long productId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(session, productId);
        redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng!");
        return "redirect:/cart";
    }

    /**
     * Xóa toàn bộ giỏ hàng
     */
    @PostMapping("/clear")
    public String clearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.clearCart(session);
        redirectAttributes.addFlashAttribute("info", "Đã xóa toàn bộ giỏ hàng.");
        return "redirect:/cart";
    }

    /**
     * Cập nhật số lượng
     */
    @PostMapping("/update")
    public String updateCart(@RequestParam("productId") Long productId,
                             @RequestParam("quantity") int quantity,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(productId);
        if (product != null) {
            int stock = product.getStock() != null ? product.getStock() : 0;
            if (quantity > stock) {
                redirectAttributes.addFlashAttribute("error", 
                    "Chỉ có thể cập nhật tối đa " + stock + " sản phẩm cho món \"" + product.getName() + "\"!");
                cartService.updateQuantity(session, productId, stock); // Set to max available
            } else {
                cartService.updateQuantity(session, productId, quantity);
            }
        }
        return "redirect:/cart";
    }
}
