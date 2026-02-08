package com.example.product_catalog_cache.service;

import com.example.product_catalog_cache.entity.Product;
import com.example.product_catalog_cache.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public ProductService(ProductRepository productRepository,
            RedisTemplate<String, Object> redisTemplate) {
        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
    }

    public Page<Product> getAllProducts(Pageable pageable) {

        String cacheKey = "products::page=" + pageable.getPageNumber()
                + "::size=" + pageable.getPageSize();

        // 1️⃣ Try Redis
        Object cached = redisTemplate.opsForValue().get(cacheKey);

        if (cached != null) {
            System.out.println("🟢 CACHE HIT: " + cacheKey);
            return (Page<Product>) cached;
        }

        // 2️⃣ DB call
        System.out.println("🔵 CACHE MISS: fetching from DB");
        Page<Product> page = productRepository.findAll(pageable);

        // 3️⃣ Save to Redis (TTL = 5 min)
        redisTemplate.opsForValue()
                .set(cacheKey, page, Duration.ofMinutes(5));

        return page;
    }

    public void invalidateProductCache() {
        redisTemplate.keys("products::*")
                .forEach(redisTemplate::delete);
    }

    public Product createProduct(Product product) {
        Product saved = productRepository.save(product);
        invalidateProductCache();
        return saved;
    }

    public Product updateProduct(Long id, Product updated) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(updated.getName());
        product.setPrice(updated.getPrice());
        product.setCategory(updated.getCategory());
        product.setStock(updated.getStock());

        Product saved = productRepository.save(product);
        invalidateProductCache();
        return saved;
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
        invalidateProductCache();
    }
}
