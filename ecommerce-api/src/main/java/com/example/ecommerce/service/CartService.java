package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    public CartItem addToCart(AddToCartRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        Optional<CartItem> existingItem = cartRepository.findByUserIdAndProductId(request.getUserId(), request.getProductId());
        
        CartItem item;
        if (existingItem.isPresent()) {
            item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            item = new CartItem();
            item.setUserId(request.getUserId());
            item.setProductId(request.getProductId());
            item.setQuantity(request.getQuantity());
        }

        return cartRepository.save(item);
    }

    public List<CartItem> getCart(String userId) {
        List<CartItem> items = cartRepository.findByUserId(userId);
        items.forEach(item -> {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            item.setProduct(product);
        });
        return items;
    }

    public void clearCart(String userId) {
        cartRepository.deleteByUserId(userId);
    }
}
