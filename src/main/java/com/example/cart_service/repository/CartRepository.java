package com.example.cart_service.repository;

import com.example.cart_service.model.Cart;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUserIdOrderByIdAsc(String userId);

    Optional<Cart> findByUserIdAndProductId(String userId, Long productId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Cart c set c.quantity = c.quantity + :qty "
            + "where c.userId = :userId and c.productId = :productId and c.quantity + :qty <= :max")
    int addQuantity(@Param("userId") String userId, @Param("productId") Long productId,
                    @Param("qty") int qty, @Param("max") int max);   // 1 = updated, 0 = no row or would exceed max

    @Transactional
    long deleteByUserIdAndProductId(String userId, Long productId);

    @Transactional
    long deleteByUserId(String userId);
}