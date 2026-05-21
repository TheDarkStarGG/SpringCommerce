package com.example.springcommerce.service;

import com.example.springcommerce.entity.CartItem;
import com.example.springcommerce.entity.Product;
import com.example.springcommerce.entity.User;

import java.util.List;

public interface CartItemService {
    void addToCart(User user, Product product);
    void increaseQuantity(User user, Long productId);
    void decreaseQuantity(User user, Long productId);
    List<CartItem> getCartItems(User user);
    double getTotalAmount(User user);
    void clearCart(User user);
}
