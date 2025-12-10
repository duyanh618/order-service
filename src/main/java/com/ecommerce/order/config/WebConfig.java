package com.ecommerce.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {
  @Bean
  public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
      @Override
      public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
          // Khai báo danh sách origin được phép khi cần credentials
          .allowedOrigins(
            "http://localhost:3000",
            "http://localhost:3001",
            "http://localhost:3002"
          )
          .allowedMethods("GET","POST","PUT","DELETE","PATCH","OPTIONS")
          .allowedHeaders("*")
          // Cho phép gửi cookie/credentials cho frontend
          .allowCredentials(true)
          .maxAge(3600);
      }
    };
  }
}