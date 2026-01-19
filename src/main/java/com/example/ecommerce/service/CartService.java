package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository repo;
    private final ProductRepository productRepo;

    public CartService(CartRepository repo, ProductRepository productRepo) {
        this.repo = repo;
        this.productRepo = productRepo;
    }

    public CartItem add(AddToCartRequest req) {
        Product product = productRepo.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < req.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        Optional<CartItem> existingItem = repo.findByUserIdAndProductId(req.getUserId(), req.getProductId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + req.getQuantity());
            return repo.save(item);
        } else {
            CartItem item = new CartItem();
            item.setUserId(req.getUserId());
            item.setProductId(req.getProductId());
            item.setQuantity(req.getQuantity());
            return repo.save(item);
        }
    }

    public List<CartItem> get(String userId) {
        return repo.findByUserId(userId);
    }

    public void clear(String userId) {
        repo.deleteByUserId(userId);
    }
}
