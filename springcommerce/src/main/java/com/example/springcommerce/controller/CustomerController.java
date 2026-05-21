package com.example.springcommerce.controller;

import com.example.springcommerce.entity.CartItem;
import com.example.springcommerce.entity.Product;
import com.example.springcommerce.entity.User;
import com.example.springcommerce.service.CartItemService;
import com.example.springcommerce.service.ProductService;
import com.example.springcommerce.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.springcommerce.entity.Order;
import com.example.springcommerce.entity.OrderItem;
import com.example.springcommerce.repository.OrderRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@Controller
public class CustomerController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartItemService cartItemService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderRepository orderRepository;



    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/customer/dashboard")
    public String customerDashboard(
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

        model.addAttribute("name", name);
        model.addAttribute("category", category);
        model.addAttribute("brand", brand);
        model.addAttribute("color", color);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "customer_dashboard";
    }

    @GetMapping("/customer/products/{id}")
    public String viewProductDetail(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        if (product == null) return "redirect:/customer/dashboard";
        model.addAttribute("product", product);
        return "customer_product-details";
    }

    @GetMapping("/customer/cart/add/{productId}")
    public String addToCart(@PathVariable Long productId, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser();
        Product product = productService.getProductById(productId);

        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "Sản phẩm không tồn tại.");
            return "redirect:/customer/dashboard";
        }

        cartItemService.addToCart(user, product);
        redirectAttributes.addFlashAttribute("success", "Đã thêm sản phẩm vào giỏ hàng.");
        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/cart")
    public String viewCart(Model model) {
        User user = userService.getCurrentUser();
        List<CartItem> cartItems = cartItemService.getCartItems(user);

        double total = cartItems.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalAmount", total);
        return "customer_cart";
    }

    @GetMapping("/customer/cart/increase/{productId}")
    public String increaseQuantity(@PathVariable Long productId) {
        User user = userService.getCurrentUser();
        cartItemService.increaseQuantity(user, productId);
        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/cart/decrease/{productId}")
    public String decreaseQuantity(@PathVariable Long productId) {
        User user = userService.getCurrentUser();
        cartItemService.decreaseQuantity(user, productId);
        return "redirect:/customer/cart";
    }

    @PostMapping("/customer/order")
    public String placeOrder(
            @RequestParam String address,
            @RequestParam String description,
            @RequestParam String payment,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.getCurrentUser();
        List<CartItem> cart = cartItemService.getCartItems(user);

        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Giỏ hàng trống.");
            return "redirect:/customer/cart";
        }

        // TODO: Lưu đơn hàng vào DB
        // Tính tổng tiền
        double total = cart.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();

        // Tạo đơn hàng
        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setDescription(description);
        order.setPaymentMethod(payment);
        order.setDate(LocalDate.now());
        order.setTotal(total);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(cartItem.getProduct());
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cartItem.getProduct().getPrice());
            orderItems.add(item);
        }

        order.setItems(orderItems);

        // Lưu đơn hàng và các item
        orderRepository.save(order);

        // Xóa giỏ hàng
        cartItemService.clearCart(user);
        redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công!");
        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/orders")
    public String viewOrders(Model model) {
        User user = userService.getCurrentUser();
        List<Order> orders = orderRepository.findByUser(user);
        model.addAttribute("orders", orders);
        return "customer_orders"; // Trùng với tên file HTML
    }

    @GetMapping("/customer/profile")
    public String viewProfile(Model model) {
        User user = userService.getCurrentUser();
        model.addAttribute("user", user);
        return "profile";
    }

    @PostMapping("/customer/profile")
    public String updateProfile(@ModelAttribute("user") User updatedUser, RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();

        // Chỉ cập nhật tên (không cập nhật email)
        currentUser.setName(updatedUser.getName());
        userService.save(currentUser); // gọi hàm save để lưu lại

        redirectAttributes.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        return "redirect:/customer/profile";
    }

    @GetMapping("/customer/change-password")
    public String showChangePasswordForm() {
        return "change-password"; // trùng tên file HTML
    }

    @PostMapping("/customer/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes
    ) {
        User user = userService.getCurrentUser();

        // Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu cũ không đúng.");
            return "redirect:/customer/change-password";
        }

        // Kiểm tra xác nhận mật khẩu mới
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Xác nhận mật khẩu không khớp.");
            return "redirect:/customer/change-password";
        }

        // Lưu mật khẩu mới
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);

        redirectAttributes.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        return "redirect:/customer/change-password";
    }
}
