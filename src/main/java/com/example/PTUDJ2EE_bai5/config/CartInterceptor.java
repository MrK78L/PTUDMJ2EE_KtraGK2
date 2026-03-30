package com.example.PTUDJ2EE_bai5.config;

import com.example.PTUDJ2EE_bai5.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Interceptor tự động truyền cartCount vào mọi page để hiện badge trên navbar
 */
@Component
public class CartInterceptor implements HandlerInterceptor {

    @Autowired
    private CartService cartService;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        if (modelAndView != null && !isRedirect(modelAndView)) {
            int cartCount = cartService.getCartCount(request.getSession(false) != null
                    ? request.getSession(false) : request.getSession());
            modelAndView.addObject("cartCount", cartCount);
        }
    }

    private boolean isRedirect(ModelAndView mav) {
        String viewName = mav.getViewName();
        return viewName != null && viewName.startsWith("redirect:");
    }
}
