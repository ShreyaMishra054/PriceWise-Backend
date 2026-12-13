package com.pricewise.user.service;

import com.pricewise.user.dto.WishlistRequest;
import com.pricewise.user.entity.WishlistItem;
import com.pricewise.user.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    @Transactional(readOnly = true)
    public List<WishlistItem> getUserWishlist(Long userId) {
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public WishlistItem addToWishlist(Long userId, WishlistRequest request) {
        return wishlistRepository.findByUserIdAndProductId(userId, request.getProductId())
                .map(existing -> {
                    existing.setCurrentLowestPrice(request.getCurrentLowestPrice());
                    return wishlistRepository.save(existing);
                })
                .orElseGet(() -> wishlistRepository.save(WishlistItem.builder()
                        .userId(userId)
                        .productId(request.getProductId())
                        .productName(request.getProductName())
                        .brand(request.getBrand())
                        .imageUrl(request.getImageUrl())
                        .trackedPrice(request.getTrackedPrice())
                        .currentLowestPrice(request.getCurrentLowestPrice())
                        .build()));
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    @Transactional(readOnly = true)
    public boolean isInWishlist(Long userId, Long productId) {
        return wishlistRepository.existsByUserIdAndProductId(userId, productId);
    }
}
