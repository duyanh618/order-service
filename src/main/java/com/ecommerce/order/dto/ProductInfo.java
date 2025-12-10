package com.ecommerce.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Locale.Category;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Data
public class ProductInfo {
    private Long id;
    
    private String name;
    
    private String description;
    private BigDecimal price;
    private String imageUrl;
    
    private Boolean isAvailable = true;
    
    private Long categoryID;
}