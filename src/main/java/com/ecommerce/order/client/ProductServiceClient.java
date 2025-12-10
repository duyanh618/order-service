package com.ecommerce.order.client;

import com.ecommerce.order.dto.ProductInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.core.ParameterizedTypeReference;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProductServiceClient {
    @Value("${services.product-service}")
    private String productURL;

    public WebClient productWeb() {
        return WebClient.builder()
                .baseUrl(productURL)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
    public ProductInfo getProductInfo(Long productId) {
        try {
            return productWeb()
                    .get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .bodyToMono(ProductInfo.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Không thể kết nối tới Product Service: " + e.getMessage());
        }
    }
    public Map<Long, String> getProductIdNameMap(List<Long> listID) {
        try {
            return productWeb()
                    .post()
                    .uri("/api/products/name")
                    .bodyValue(listID)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<Long, String>>() {})
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Không thể kết nối tới Product Service: " + e.getMessage());
        }
    }
}