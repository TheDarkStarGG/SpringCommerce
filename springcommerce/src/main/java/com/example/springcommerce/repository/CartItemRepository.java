package com.example.springcommerce.repository;

import com.example.springcommerce.entity.CartItem;
import com.example.springcommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct_Id(User user, Long productId);
    @Transactional
    void deleteByUser(User user);
}
