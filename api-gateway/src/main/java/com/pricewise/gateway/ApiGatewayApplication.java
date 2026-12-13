package com.pricewise.gateway;

import com.pricewise.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public JwtUtil jwtUtil(
            @Value("${pricewise.jwt.secret:PriceWiseSuperSecretKeyForJwtSigning2026MustBeAtLeast64BytesLong!}") String secret,
            @Value("${pricewise.jwt.expiration-ms:86400000}") long expirationMs) {
        return new JwtUtil(secret, expirationMs);
    }
}
