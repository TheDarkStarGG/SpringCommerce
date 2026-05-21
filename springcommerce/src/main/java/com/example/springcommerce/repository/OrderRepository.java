package com.example.springcommerce.repository;

import com.example.springcommerce.entity.Order;
import com.example.springcommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
    List<Order> findByApprovedTrue();
}
