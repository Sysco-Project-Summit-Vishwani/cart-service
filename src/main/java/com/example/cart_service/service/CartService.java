package com.example.cart_service.service;

import com.example.cart_service.dto.CartDTO;
import java.util.List;
public interface CartService {
    List<CartDTO> getCart(String userId);
    CartDTO addItem(String userId, Long productId, Integer quantity);
    CartDTO setQuantity(String userId, Long productId, Integer quantity);
    void removeItem(String userId, Long productId);
    void clear(String userId);
}