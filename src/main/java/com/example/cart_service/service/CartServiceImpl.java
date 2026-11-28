package com.example.cart_service.service;

import com.example.cart_service.exception.CartNotFoundException;
import com.example.cart_service.dto.CartDTO;
import com.example.cart_service.exception.InvalidRequestException;
import com.example.cart_service.model.Cart;
import com.example.cart_service.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
public class CartServiceImpl implements CartService {

    static final int MAX_QUANTITY = 99;

    private final CartRepository cartRepository;

    public CartServiceImpl(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Override
    public List<CartDTO> getCart(String userId) {
        return cartRepository.findByUserIdOrderByIdAsc(requireUser(userId)).stream().map(this::toDto).toList();
    }


    @Override
    public CartDTO addItem(
            String userId, Long productId, Integer quantity) {

        String user = requireUser(userId);
        requireProduct(productId);
        int qty = requireQuantity(quantity);

        for (int attempt = 0; attempt < 5; attempt++) {

            // Attempt an atomic quantity increment
            if (cartRepository.addQuantity(
                    user, productId, qty, MAX_QUANTITY) == 1) {

                return toDto(find(user, productId));
            }

            Optional<Cart> existing =
                    cartRepository.findByUserIdAndProductId(
                            user, productId);

            if (existing.isPresent()) {

                // Check whether the quantity limit is actually exceeded
                if (existing.get().getQuantity() + qty > MAX_QUANTITY) {
                    throw new InvalidRequestException(
                            "Quantity per product can't exceed "
                                    + MAX_QUANTITY);
                }

                // Another thread may have inserted the record.
                // Retry the atomic increment.
                continue;
            }

            try {
                return toDto(
                        cartRepository.save(
                                new Cart(user, productId, qty)
                        )
                );

            } catch (DataIntegrityViolationException e) {
                // Another thread may have inserted the same product.
                // Retry the atomic increment.
            }
        }

        throw new IllegalStateException(
                "Could not add item after retries");
    }

    @Override
    public CartDTO setQuantity(String userId, Long productId, Integer quantity) {
        String user = requireUser(userId);
        requireProduct(productId);
        int qty = requireQuantity(quantity);
        Cart item = cartRepository.findByUserIdAndProductId(user, productId)
                .orElseGet(() -> new Cart(user, productId, qty));
        item.setQuantity(qty);
        return toDto(cartRepository.save(item));
    }

    @Override
    public void removeItem(String userId, Long productId) {
        requireProduct(productId);
        cartRepository.deleteByUserIdAndProductId(requireUser(userId), productId);
    }

    @Override
    public void clear(String userId) {
        cartRepository.deleteByUserId(requireUser(userId));
    }

    private Cart find(String user, Long productId) {
        return cartRepository.findByUserIdAndProductId(user, productId).orElseThrow();
    }

    private String requireUser(String userId) {
        if (userId == null || userId.isBlank() || userId.trim().length() > 100) {
            throw new InvalidRequestException("A valid user id is required");
        }
        return userId.trim();
    }

    private void requireProduct(Long productId) {
        if (productId == null || productId <= 0) throw new InvalidRequestException("productId is required");
    }

    private int requireQuantity(Integer quantity) {
        if (quantity == null || quantity < 1 || quantity > MAX_QUANTITY) {
            throw new InvalidRequestException("quantity must be between 1 and " + MAX_QUANTITY);
        }
        return quantity;
    }

    private CartDTO toDto(Cart c) { return new CartDTO(c.getProductId(), c.getQuantity()); }
}