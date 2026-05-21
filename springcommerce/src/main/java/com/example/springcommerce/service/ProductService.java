package com.example.springcommerce.service;

import com.example.springcommerce.entity.Product;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {
    void saveProduct(Product product, MultipartFile imageFile) throws IOException;
    List<Product> getAllProducts();
    List<Product> filterProducts(String name, String category, String brand, String color, Double minPrice, Double maxPrice);
    Product getProductById(Long id);
    void updateProduct(Product product, MultipartFile imageFile) throws IOException;
    void deleteProduct(Long id);
}
