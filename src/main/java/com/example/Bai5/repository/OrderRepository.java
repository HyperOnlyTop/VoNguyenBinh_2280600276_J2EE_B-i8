package com.example.Bai5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.Bai5.model.Order;
import com.example.Bai5.model.Account;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    @Query("SELECT o FROM Order o ORDER BY o.id DESC")
    List<Order> findAllByOrderByIdDesc();

    @Query("SELECT o FROM Order o WHERE o.account = :account ORDER BY o.id DESC")
    List<Order> findByAccountOrderByIdDesc(@Param("account") Account account);
}
