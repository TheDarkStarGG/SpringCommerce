package com.example.springcommerce.controller;

import com.example.springcommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import com.example.springcommerce.entity.Product;

import com.example.springcommerce.entity.Order;
import com.example.springcommerce.repository.OrderRepository;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) String color,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        Model model
    ) {
        List<Product> products = productService.filterProducts(name, category, brand, color, minPrice, maxPrice);
        model.addAttribute("products", products);

        // Truyền lại input để giữ dữ liệu trong form
        model.addAttribute("name", name);
        model.addAttribute("category", category);
        model.addAttribute("brand", brand);
        model.addAttribute("color", color);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "admin_dashboard";
    }

    @GetMapping("/admin/orders")
    public String viewOrders(Model model) {
        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);
        return "admin_orders";
    }
    @PostMapping("/admin/orders/approve/{id}")
    public String approveOrder(@PathVariable Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order != null && !order.isApproved()) {
            order.setApproved(true);
            orderRepository.save(order);
        }
        return "redirect:/admin/orders";
    }

    @GetMapping("/admin/analytics")
    public String viewAnalytics(Model model) {
        List<Order> approvedOrders = orderRepository.findByApprovedTrue();

        int totalOrders = approvedOrders.size();
        double totalEarnings = approvedOrders.stream()
                .mapToDouble(Order::getTotal)
                .sum();

        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalEarnings", totalEarnings);

        return "admin_analytics";
    }
}
