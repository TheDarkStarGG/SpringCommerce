package com.example.springcommerce.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cho phép truy cập ảnh từ D:/uploads/ qua đường dẫn /uploads/**
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/D:/uploads/");
    }
}
