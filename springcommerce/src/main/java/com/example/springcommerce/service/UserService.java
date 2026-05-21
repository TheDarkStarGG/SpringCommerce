package com.example.springcommerce.service;

import com.example.springcommerce.entity.User;

public interface UserService {
    void register(User user);
    User getByEmail(String email);
    User getCurrentUser();
    void save(User user);
}