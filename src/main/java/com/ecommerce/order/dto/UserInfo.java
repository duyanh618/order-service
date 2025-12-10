package com.ecommerce.order.dto;

import lombok.Data;

@Data
public class UserInfo {
    private Long userId;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String role;
    public UserInfo(Long userId, String email, String fullName, String phone, String address, String role) {
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }
    

}