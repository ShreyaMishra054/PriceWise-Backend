package com.pricewise.notification.repository;

import com.pricewise.notification.entity.NotificationEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<NotificationEntry, Long> {
    List<NotificationEntry> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<NotificationEntry> findByIdAndUserId(Long id, Long userId);
    boolean existsByEventKey(String eventKey);
}
