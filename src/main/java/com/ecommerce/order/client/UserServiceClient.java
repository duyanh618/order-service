package com.ecommerce.order.client;

import com.ecommerce.order.dto.UserInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class UserServiceClient {
    @Value("${services.user-service}")
    private String userURL;

    @Bean
    public WebClient userWeb() {
        return WebClient.builder()
                .baseUrl(userURL)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    public UserInfo getUserInfo(Long userId) {
        try {
            return userWeb()
                    .get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .bodyToMono(UserInfo.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Không thể kết nối tới User Service: " + e.getMessage());
        }
    }
}