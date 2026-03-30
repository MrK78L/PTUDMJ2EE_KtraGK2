package com.example.PTUDJ2EE_bai5.repository;

import com.example.PTUDJ2EE_bai5.model.OrderDetail;
import com.example.PTUDJ2EE_bai5.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    List<OrderDetail> findByOrder(Order order);
}
