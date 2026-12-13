package com.pricewise.notification.repository;

import com.pricewise.notification.entity.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {
    List<PriceAlert> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<PriceAlert> findByProductIdAndStatus(Long productId, String status);
    Optional<PriceAlert> findByIdAndUserId(Long id, Long userId);
}
