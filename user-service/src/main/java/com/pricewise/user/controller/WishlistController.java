package com.pricewise.user.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.user.dto.WishlistRequest;
import com.pricewise.user.entity.WishlistItem;
import com.pricewise.user.security.JwtAuthenticationFilter.AuthenticatedUser;
import com.pricewise.user.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WishlistItem>>> list(@AuthenticationPrincipal AuthenticatedUser currentUser) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.getUserWishlist(currentUser.id())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WishlistItem>> add(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @Valid @RequestBody WishlistRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(wishlistService.addToWishlist(currentUser.id(), request), "Saved to wishlist"));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> remove(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable Long productId) {
        wishlistService.removeFromWishlist(currentUser.id(), productId);
        return ResponseEntity.ok(ApiResponse.ok(null, "Removed from wishlist"));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> check(
            @AuthenticationPrincipal AuthenticatedUser currentUser,
            @PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("inWishlist", wishlistService.isInWishlist(currentUser.id(), productId))));
    }
}
