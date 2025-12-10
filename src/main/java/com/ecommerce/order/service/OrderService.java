package com.ecommerce.order.service;

import com.ecommerce.order.client.*;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.entity.*;
import com.ecommerce.order.client.*;
import com.ecommerce.order.repository.OrderItemRepository;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceClient;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    
    @Transactional
    public OrderDTO createOrder(OrderRequest request, Long userId) {
        
        // Kiểm tra request có items không
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException("Order must have at least one item");
        }
        
        // Tạo order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setOrderDate(LocalDateTime.now());
        order.setUserID(userId);
        order.setSubtotal(request.getSubtotal() != null ? request.getSubtotal() : BigDecimal.ZERO);
        order.setDeliveryFee(request.getDeliveryFee() != null ? request.getDeliveryFee() : BigDecimal.ZERO);
        order.setDiscount(request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO);
        order.setTotal(request.getTotal() != null ? request.getTotal() : BigDecimal.ZERO);
        order.setStatus(Order.OrderStatus.PENDING);
        
        if (request.getDeliveryInfo() != null) {
            order.setDeliveryAddress(request.getDeliveryInfo().getAddress());
            order.setCustomerName(request.getDeliveryInfo().getName());
            order.setCustomerPhone(request.getDeliveryInfo().getPhone());
        } else {
            // Sử dụng thông tin user nếu không có deliveryInfo
            UserInfo user = userServiceClient.getUserInfo(userId);
            order.setDeliveryAddress(user.getAddress());
            order.setCustomerName(user.getFullName());
            order.setCustomerPhone(user.getPhone());
        }
        
        order.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "cod");
        
        Order savedOrder = orderRepository.save(order);
        
        // Tạo order items
        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            ProductInfo product = productServiceClient.getProductInfo(itemRequest.getProductId());
            if (product == null) {
                throw new RuntimeException("Product not found: ID " + itemRequest.getProductId());
            }
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProductID(product.getId());
            orderItem.setQuantity(itemRequest.getQuantity() != null ? itemRequest.getQuantity() : 1);
            orderItem.setPrice(product.getPrice() != null ? product.getPrice() : BigDecimal.ZERO);
            
            BigDecimal itemTotal = orderItem.getPrice().multiply(
                BigDecimal.valueOf(orderItem.getQuantity())
            );
            orderItem.setTotal(itemTotal);
            
            orderItemRepository.save(orderItem);
        }
        
        // Xóa giỏ hàng
        cartItemRepository.deleteByUserID(userId);
        
        return convertToDTO(savedOrder);
    }
    
    public List<OrderDTO> getUserOrders(Long userId) {
        
        List<Order> orders = orderRepository.findByUserIDOrderByOrderDateDesc(userId);
        return orders.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public OrderDTO getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Kiểm tra user có quyền xem order này không
        if (!order.getUserID().equals(userId)) {
            throw new RuntimeException("Unauthorized to view this order");
        }
        
        return convertToDTO(order);
    }
    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public OrderDTO cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));
        
        // Kiểm tra user có quyền hủy order này không
        if (!order.getUserID().equals(userId)) {
            throw new RuntimeException("Unauthorized to cancel this order");
        }
        
        // Chỉ hủy được khi order còn pending
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể hủy đơn hàng khi còn ở trạng thái chờ xác nhận");
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
        
        return convertToDTO(cancelledOrder);
    }
    
    private String generateOrderNumber() {
        return "CHODO-" + 
               LocalDateTime.now().toLocalDate().toString().replace("-", "") + 
               "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setOrderDate(order.getOrderDate());
        dto.setSubtotal(order.getSubtotal());
        dto.setDeliveryFee(order.getDeliveryFee());
        dto.setDiscount(order.getDiscount());
        dto.setTotal(order.getTotal());
        dto.setStatus(order.getStatus().name().toLowerCase());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerPhone(order.getCustomerPhone());
        
        // Chuyển đổi items
        if (order.getItems() != null) {
            List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(item -> {
                    OrderItemDTO itemDTO = new OrderItemDTO();
                    ProductInfo product = productServiceClient.getProductInfo(item.getProductID());
                    itemDTO.setProductId(product.getId());
                    itemDTO.setProductName(product.getName());
                    itemDTO.setQuantity(item.getQuantity());
                    itemDTO.setPrice(item.getPrice());
                    itemDTO.setTotal(item.getTotal());
                    return itemDTO;
                })
                .collect(Collectors.toList());
            
            dto.setItems(itemDTOs);
        }
        
        // User info
        if (order.getUserID() != null) {
            UserInfo userDTO = userServiceClient.getUserInfo(order.getUserID());
            dto.setUser(userDTO);
        }
        
        return dto;
    }
    public Map<Long, String> getProductIdNameMap() {
        List<Long> listID = orderItemRepository.findDistinctProductIdBy();
        return productServiceClient.getProductIdNameMap(listID);
    }
}