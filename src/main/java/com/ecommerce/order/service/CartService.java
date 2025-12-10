package com.ecommerce.order.service;

import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.repository.CartItemRepository;
import com.ecommerce.order.client.*;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    
    private final CartItemRepository cartItemRepository;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceClient;
    private final ModelMapper modelMapper;
    
    public List<CartItemDTO> getCart(Long userId) {
        List<CartItem> cartItems = cartItemRepository.findByUserID(userId);
        
        return cartItems.stream()
            .map(cartItem -> {
                CartItemDTO dto = modelMapper.map(cartItem, CartItemDTO.class);
                
                // Lấy thông tin product
                if (cartItem.getProductID() != null) {
                    ProductInfo product = productServiceClient
                        .getProductInfo(cartItem.getProductID());
                    
                    dto.setProduct(product);
                }
                
                return dto;
            }).collect(Collectors.toList());
    }
    
    @Transactional
    public List<CartItemDTO> addToCart(Long userId, Long productId, Integer quantity) {
        UserInfo user = userServiceClient.getUserInfo(userId);
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        ProductInfo product = productServiceClient.getProductInfo(productId);
        if (product == null) {
            throw new RuntimeException("Product not found");
        }
        
        // Kiểm tra sản phẩm đã có trong giỏ hàng chưa
        CartItem existingItem = cartItemRepository
            .findByUserIDAndProductID(userId, productId)
            .orElse(null);
        
        if (existingItem != null) {
            // Cập nhật số lượng
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            // Thêm mới
            CartItem newItem = new CartItem();
            newItem.setUserID(userId);
            newItem.setProductID(productId);
            newItem.setQuantity(quantity);
            cartItemRepository.save(newItem);
        }
        
        return getCart(userId);
    }
    
    @Transactional
    public List<CartItemDTO> updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        // Kiểm tra user có quyền chỉnh sửa
        if (!cartItem.getUserID().equals(userId)) {
            throw new RuntimeException("Unauthorized to update this cart item");
        }
        
        if (quantity <= 0) {
            // Xóa nếu quantity <= 0
            cartItemRepository.delete(cartItem);
        } else {
            // Cập nhật quantity
            cartItem.setQuantity(quantity);
            cartItemRepository.save(cartItem);
        }
        
        return getCart(userId);
    }
    
    @Transactional
    public List<CartItemDTO> removeFromCart(Long userId, Long cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
            .orElseThrow(() -> new RuntimeException("Cart item not found"));
        
        // Kiểm tra user có quyền xóa
        if (!cartItem.getUserID().equals(userId)) {
            throw new RuntimeException("Unauthorized to remove this cart item");
        }
        
        cartItemRepository.delete(cartItem);
        return getCart(userId);
    }
    
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserID(userId);
    }
    
    public Integer getCartCount(Long userId) {
        return cartItemRepository.countByUserID(userId);
    }
}