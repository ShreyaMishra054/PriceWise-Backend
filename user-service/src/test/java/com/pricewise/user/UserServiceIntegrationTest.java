package com.pricewise.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricewise.user.dto.AuthRequest;
import com.pricewise.user.dto.RegisterRequest;
import com.pricewise.user.dto.WishlistRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerLoginAndWishlistFlowWorksEndToEnd() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setName("Rohan Kapoor");
        register.setEmail("rohan.test@pricewise.in");
        register.setPassword("Secret@123");

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.email").value("rohan.test@pricewise.in"))
                .andExpect(jsonPath("$.data.user.role").value("USER"))
                .andReturn();

        // Duplicate registration should fail with 400
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        // Login with valid credentials
        AuthRequest login = new AuthRequest();
        login.setEmail("rohan.test@pricewise.in");
        login.setPassword("Secret@123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // Wrong password should return 401
        login.setPassword("WrongPassword");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isUnauthorized());

        // Access protected /api/auth/me with JWT
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Rohan Kapoor"));

        // Add item to wishlist
        WishlistRequest wish = new WishlistRequest();
        wish.setProductId(1L);
        wish.setProductName("Men's Black Hoodie");
        wish.setBrand("UrbanThread");
        wish.setCurrentLowestPrice(BigDecimal.valueOf(1249));

        mockMvc.perform(post("/api/wishlist")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wish)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.productId").value(1));

        // Non-admin user cannot access /api/admin/users
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void validationRejectsInvalidRegistrationInput() throws Exception {
        RegisterRequest invalid = new RegisterRequest();
        invalid.setName("A");
        invalid.setEmail("not-an-email");
        invalid.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }
}
