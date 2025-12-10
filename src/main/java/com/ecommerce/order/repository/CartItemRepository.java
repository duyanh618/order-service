package com.ecommerce.order.repository;

import com.ecommerce.order.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserID(Long userId);
    Optional<CartItem> findByUserIDAndProductID(Long userId, Long productId);
    void deleteByUserID(Long userId);
    Integer countByUserID(Long userId);
}