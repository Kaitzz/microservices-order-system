package com.example.product_service.service;

import com.example.product_service.model.Product;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public Product createProduct(Product product) {
        Long id = idGenerator.getAndIncrement();
        product.setId(id);
        products.put(id, product);
        return product;
    }

    public Collection<Product> getAllProducts() {
        return products.values();
    }

    public Product getProductById(Long id) {
        return products.get(id);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = products.get(id);

        if (existingProduct == null) {
            return null;
        }

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQuantity(updatedProduct.getQuantity());

        return existingProduct;
    }

    public void deleteProduct(Long id) {
        products.remove(id);
    }

    public boolean reserveInventory(Long productId, int quantity) {
        Product product = products.get(productId);
        if (product == null || quantity <= 0) {return false;}
        synchronized (product) {
            if (product.getQuantity() < quantity) {return false;}
            product.setQuantity(product.getQuantity() - quantity);
        }
        return true;
    }
}
