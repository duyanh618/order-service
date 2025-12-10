package com.ecommerce.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> {})              // dùng cấu hình CORS từ WebConfig
            .csrf(csrf -> csrf.disable())  // tắt CSRF cho REST API
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()  // cho phép tất cả endpoint
            );
        return http.build();
    }
}

