package com.example.PTUDJ2EE_bai5.repository;

import com.example.PTUDJ2EE_bai5.model.Order;
import com.example.PTUDJ2EE_bai5.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByAccountOrderByOrderDateDesc(Account account);
}
