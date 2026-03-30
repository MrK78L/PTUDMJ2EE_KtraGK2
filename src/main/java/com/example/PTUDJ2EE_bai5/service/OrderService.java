package com.example.PTUDJ2EE_bai5.service;

import com.example.PTUDJ2EE_bai5.model.*;
import com.example.PTUDJ2EE_bai5.repository.AccountRepository;
import com.example.PTUDJ2EE_bai5.repository.OrderDetailRepository;
import com.example.PTUDJ2EE_bai5.repository.OrderRepository;
import com.example.PTUDJ2EE_bai5.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Câu 7: Đặt hàng - tạo Order + OrderDetail + lưu DB
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CartService cartService;

    /**
     * Kiểm tra xem giỏ hàng có đủ tồn kho không.
     * Trả về tên sản phẩm lỗi đầu tiên, hoặc null nếu tất cả OK.
     */
    public String validateStock(HttpSession session) {
        List<CartItem> cartItems = cartService.getCart(session);
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product == null) {
                return "Sản phẩm \"" + item.getProductName() + "\" không còn tồn tại!";
            }
            int currentStock = product.getStock() != null ? product.getStock() : 0;
            if (item.getQuantity() > currentStock) {
                return "Sản phẩm \"" + product.getName() + "\" chỉ còn " + currentStock + " cái trong kho!";
            }
        }
        return null; // OK
    }

    /**
     * Thực hiện checkout:
     * 1. Validate tồn kho
     * 2. Tạo Order với tổng tiền
     * 3. Tạo OrderDetail cho từng item
     * 4. Giảm stock của từng sản phẩm (logic mới)
     * 5. Lưu vào DB
     * 6. Xóa giỏ hàng trong session
     */
    @Transactional
    public Order checkout(HttpSession session, String username) {
        List<CartItem> cartItems = cartService.getCart(session);
        if (cartItems.isEmpty()) {
            return null;
        }

        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Tính tổng tiền
        double totalAmount = cartService.getTotalAmount(session);

        // Tạo Order
        Order order = new Order(account, totalAmount);
        Order savedOrder = orderRepository.save(order);

        // Tạo OrderDetail + GIẢM STOCK cho từng sản phẩm
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

            // Giảm stock
            int currentStock = product.getStock() != null ? product.getStock() : 0;
            int newStock = Math.max(0, currentStock - item.getQuantity());
            product.setStock(newStock);
            productRepository.save(product); // lưu stock mới

            // Tạo order detail
            OrderDetail detail = new OrderDetail(savedOrder, product, item.getQuantity());
            orderDetailRepository.save(detail);
        }

        // Xóa giỏ hàng session sau khi đặt hàng thành công
        cartService.clearCart(session);

        return savedOrder;
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Order> getOrdersByAccount(String username) {
        Account account = accountRepository.findByUsername(username).orElse(null);
        if (account == null) return List.of();
        return orderRepository.findByAccountOrderByOrderDateDesc(account);
    }
}
