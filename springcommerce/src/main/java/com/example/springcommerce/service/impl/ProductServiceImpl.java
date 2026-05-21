package com.example.springcommerce.service.impl;

import com.example.springcommerce.entity.Product;
import com.example.springcommerce.repository.ProductRepository;
import com.example.springcommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepo;

    @Override
    public void saveProduct(Product product, MultipartFile imageFile) throws IOException {
        System.out.println(">>> Saving product: " + product.getName());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            String uploadDir = "D:/uploads/";
            File uploadPath = new File(uploadDir);
            if (!uploadPath.exists()) {
                uploadPath.mkdirs();
            }
            File dest = new File(uploadDir + filename);
            imageFile.transferTo(dest);
            product.setImageUrl("/uploads/" + filename);
        }

        productRepo.save(product);
        System.out.println(">>> Product saved to DB");
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return productRepo.findById(id).orElse(null);
    }

    @Override
    public void updateProduct(Product product, MultipartFile imageFile) throws IOException {
        Product existing = productRepo.findById(product.getId()).orElse(null);
        if (existing == null) return;

        existing.setName(product.getName());
        existing.setCategory(product.getCategory());
        existing.setBrand(product.getBrand());
        existing.setColor(product.getColor());
        existing.setPrice(product.getPrice());
        existing.setDescription(product.getDescription());

        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + imageFile.getOriginalFilename();
            String uploadDir = "D:/uploads/"; // dùng đường dẫn ngoài để tránh lỗi tomcat
            File dest = new File(uploadDir + filename);
            if (!dest.getParentFile().exists()) {
                dest.getParentFile().mkdirs();
            }
            imageFile.transferTo(dest);
            existing.setImageUrl("/uploads/" + filename);
        }

        productRepo.save(existing);
    }
    @Override
    public void deleteProduct(Long id) {
        productRepo.deleteById(id);
    }
    @Override
    public List<Product> filterProducts(String name, String category, String brand, String color, Double minPrice, Double maxPrice) {
        return productRepo.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            if (category != null && !category.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("category")), "%" + category.toLowerCase() + "%"));
            if (brand != null && !brand.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("brand")), "%" + brand.toLowerCase() + "%"));
            if (color != null && !color.isEmpty())
                predicates.add(cb.like(cb.lower(root.get("color")), "%" + color.toLowerCase() + "%"));
            if (minPrice != null && minPrice >= 0)
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));

            if (maxPrice != null && maxPrice >= 0)
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));

            // Nếu có cả 2 min & max và min > max => swap lại
            if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
                predicates.removeIf(p -> true); // xóa hết để tránh sai
                predicates.add(cb.between(root.get("price"), maxPrice, minPrice));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }
}
