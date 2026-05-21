package com.example.springcommerce.service.impl;

import com.example.springcommerce.entity.Role;
import com.example.springcommerce.entity.User;
import com.example.springcommerce.repository.UserRepository;
import com.example.springcommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.CUSTOMER);
        userRepo.save(user);
    }

    @Override
    public User getByEmail(String email) {
        return userRepo.findByEmail(email).orElse(null);
    }

    // ✅ Hàm mới thêm: dùng trong CustomerController
    @Override
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName(); // Giả sử email là username
        return getByEmail(email);
    }
    @Override
    public void save(User user) {
        userRepo.save(user);
    }
}
