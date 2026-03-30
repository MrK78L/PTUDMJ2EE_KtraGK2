package com.example.PTUDJ2EE_bai5.config;

import com.example.PTUDJ2EE_bai5.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig KHÔNG chứa PasswordEncoder bean nữa.
 * PasswordEncoder đã được chuyển sang PasswordConfig để tránh circular dependency.
 *
 * Chuỗi phụ thuộc cũ (lỗi):
 *   SecurityConfig → AccountService → PasswordEncoder → SecurityConfig  (vòng lặp!)
 *
 * Chuỗi phụ thuộc mới (đúng):
 *   PasswordConfig → (cung cấp PasswordEncoder)
 *   AccountService → PasswordEncoder (từ PasswordConfig) ✔
 *   SecurityConfig → AccountService ✔  (không còn vòng lặp)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private AccountService accountService;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                // ── Public: trang chủ, đăng nhập, đăng ký, static files ─────
                .requestMatchers(
                    "/", "/login", "/register",
                    "/uploads/**", "/css/**", "/js/**", "/images/**"
                ).permitAll()
                // Public shop: xem sản phẩm, tìm kiếm, lọc (không cần đăng nhập)
                .requestMatchers("/products", "/products/").permitAll()
                // ── User: phải đăng nhập mới thêm giỏ hàng / đặt hàng ───────
                .requestMatchers("/cart/**", "/order/**").authenticated()
                // ── Admin only: quản lý sản phẩm, danh mục ──────────────────
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // ── Mọi request khác yêu cầu đăng nhập ─────────────────────
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }
}
