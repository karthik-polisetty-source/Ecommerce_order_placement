package com.ecommerce.utills;

import com.ecommerce.entity.Product;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class InventoryUtil {

    @Autowired
    private ProductRepository productRepository;

    public boolean isInStock(Long productId, int quantity) {
        Optional<Product> product = productRepository.findById(productId);
        return product.map(p -> p.getStock() >= quantity).orElse(false);
    }

    public boolean deductStock(Long productId, int quantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            if (product.getStock() >= quantity) {
                product.setStock(product.getStock() - quantity);
                productRepository.save(product);
                return true;
            }
        }
        return false;
    }
}
