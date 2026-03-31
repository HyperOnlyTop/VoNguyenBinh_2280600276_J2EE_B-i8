package com.example.Bai5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Bai5.model.OrderDetail;
import java.util.List;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    List<OrderDetail> findByOrderId(Long orderId);
}
