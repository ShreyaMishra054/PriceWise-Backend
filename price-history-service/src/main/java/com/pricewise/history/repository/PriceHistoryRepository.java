package com.pricewise.history.repository;

import com.pricewise.history.entity.PriceHistoryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntry, Long> {
    List<PriceHistoryEntry> findByProductIdAndRecordedAtGreaterThanEqualOrderByRecordedAtAsc(
            Long productId, Instant from);
    List<PriceHistoryEntry> findByProductIdOrderByRecordedAtAsc(Long productId);
}
