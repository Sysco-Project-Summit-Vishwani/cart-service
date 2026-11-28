package com.example.cart_service.controller;


import com.example.cart_service.dto.CartDTO;
import com.example.cart_service.service.CartService;
import com.example.cart_service.service.CartServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CartController extends AbstractController {

    private static final String USER = "X-User-Id";
    private final CartService cartService;

    public CartController(CartService cartService) { this.cartService = cartService; }

    @GetMapping
    public ResponseEntity<List<CartDTO>> getCart(@RequestHeader(USER) String userId) {
        return successResponse(cartService.getCart(userId), HttpStatus.OK);
    }

    @PostMapping("/items")
    public ResponseEntity<CartDTO> addItem(@RequestHeader(USER) String userId, @RequestBody CartDTO body) {
        return successResponse(cartService.addItem(userId, body.getProductId(), body.getQuantity()), HttpStatus.OK);
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartDTO> setQuantity(@RequestHeader(USER) String userId,
                                               @PathVariable Long productId, @RequestBody CartDTO body) {
        return successResponse(cartService.setQuantity(userId, productId, body.getQuantity()), HttpStatus.OK);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeItem(@RequestHeader(USER) String userId, @PathVariable Long productId) {
        cartService.removeItem(userId, productId);
        return noContentResponse();
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@RequestHeader(USER) String userId) {
        cartService.clear(userId);
        return noContentResponse();
    }
}