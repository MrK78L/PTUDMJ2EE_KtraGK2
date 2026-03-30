package com.example.PTUDJ2EE_bai5.service;

import com.example.PTUDJ2EE_bai5.model.CartItem;
import com.example.PTUDJ2EE_bai5.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Câu 5 + 6: Giỏ hàng lưu trong Session, không lưu DB cho đến khi checkout
 */
@Service
public class CartService {

    private static final String CART_KEY = "CART";

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCartMap(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute(CART_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(CART_KEY, cart);
        }
        return cart;
    }

    /** Thêm sản phẩm vào giỏ hàng (nếu đã có thì tăng qty) */
    public void addToCart(HttpSession session, Product product, int quantity) {
        Map<Long, CartItem> cart = getCartMap(session);
        if (cart.containsKey(product.getId())) {
            cart.get(product.getId()).increaseQuantity(quantity);
        } else {
            CartItem item = new CartItem(
                product.getId(),
                product.getName(),
                product.getImage(),
                product.getPrice(),
                quantity
            );
            cart.put(product.getId(), item);
        }
        session.setAttribute(CART_KEY, cart);
    }

    /** Lấy danh sách giỏ hàng */
    public List<CartItem> getCart(HttpSession session) {
        return new ArrayList<>(getCartMap(session).values());
    }

    /** Xóa 1 sản phẩm khỏi giỏ */
    public void removeFromCart(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getCartMap(session);
        cart.remove(productId);
        session.setAttribute(CART_KEY, cart);
    }

    /** Xóa toàn bộ giỏ */
    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_KEY);
    }

    /** Tổng tiền giỏ hàng */
    public double getTotalAmount(HttpSession session) {
        return getCartMap(session).values().stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    /** Số lượng item trong giỏ (để hiển thị badge trên navbar) */
    public int getCartCount(HttpSession session) {
        return getCartMap(session).values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /** Lấy số lượng của một sản phẩm cụ thể đang có trong giỏ */
    public int getQuantityInCart(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getCartMap(session);
        CartItem item = cart.get(productId);
        return item != null ? item.getQuantity() : 0;
    }

    /** Cập nhật số lượng */
    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        Map<Long, CartItem> cart = getCartMap(session);
        if (cart.containsKey(productId)) {
            if (quantity <= 0) {
                cart.remove(productId);
            } else {
                cart.get(productId).setQuantity(quantity);
            }
        }
        session.setAttribute(CART_KEY, cart);
    }
}
