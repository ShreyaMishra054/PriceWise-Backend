package com.pricewise.comparison.repository;

import com.pricewise.comparison.entity.ComparisonLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComparisonLogRepository extends JpaRepository<ComparisonLog, Long> {
}
