package com.example.springcommerce.service.impl;

import com.example.springcommerce.entity.CartItem;
import com.example.springcommerce.entity.Product;
import com.example.springcommerce.entity.User;
import com.example.springcommerce.repository.CartItemRepository;
import com.example.springcommerce.service.CartItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartItemServiceImpl implements CartItemService {

    @Autowired
    private CartItemRepository cartItemRepo;

    @Override
    public void addToCart(User user, Product product) {
        CartItem cartItem = cartItemRepo.findByUserAndProduct_Id(user, product.getId()).orElse(null);
        if (cartItem != null) {
            cartItem.increment();
        } else {
            cartItem = new CartItem(product, user, 1);
        }
        cartItemRepo.save(cartItem);
    }

    @Override
    public void increaseQuantity(User user, Long productId) {
        cartItemRepo.findByUserAndProduct_Id(user, productId).ifPresent(item -> {
            item.increment();
            cartItemRepo.save(item);
        });
    }

    @Override
    public void decreaseQuantity(User user, Long productId) {
        cartItemRepo.findByUserAndProduct_Id(user, productId).ifPresent(item -> {
            item.decrement();
            if (item.getQuantity() <= 0) {
                cartItemRepo.delete(item);
            } else {
                cartItemRepo.save(item);
            }
        });
    }

    @Override
    public List<CartItem> getCartItems(User user) {
        return cartItemRepo.findByUser(user);
    }

    @Override
    public double getTotalAmount(User user) {
        return getCartItems(user).stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
    }

    @Override
    @Transactional
    public void clearCart(User user) {
        cartItemRepo.deleteByUser(user);
    }
}
