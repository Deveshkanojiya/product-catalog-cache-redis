package com.example.product_catalog_cache.config;

import com.example.product_catalog_cache.entity.Product;
import com.example.product_catalog_cache.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Configuration
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {

        long count = productRepository.count();
        if (count >= 30000) {
            System.out.println("✅ Bulk data already present: " + count);
            return;
        }

        System.out.println("🚀 Inserting bulk product data...");

        String[] categories = {
                "electronics",
                "fashion",
                "books",
                "home",
                "sports"
        };

        Random random = new Random();
        List<Product> products = new ArrayList<>();

        for (int i = 1; i <= 30000; i++) {
            Product product = Product.builder()
                    .name("Product-" + i)
                    .price(100.0 + random.nextInt(5000))
                    .category(categories[random.nextInt(categories.length)])
                    .stock(random.nextInt(100))
                    .createdAt(LocalDateTime.now())
                    .build();

            products.add(product);

            // batch insert every 1000
            if (products.size() == 1000) {
                productRepository.saveAll(products);
                products.clear();
            }
        }

        // remaining
        productRepository.saveAll(products);

        System.out.println("✅ Bulk data insertion completed");
    }
}
