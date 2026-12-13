package com.pricewise.history.service;

import com.pricewise.common.dto.PriceHistorySummaryDto;
import com.pricewise.common.dto.PricePointDto;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.history.entity.PriceHistoryEntry;
import com.pricewise.history.repository.PriceHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceHistoryService {

    private final PriceHistoryRepository repository;

    @Transactional(readOnly = true)
    public PriceHistorySummaryDto getHistory(Long productId, String range) {
        String normalizedRange = range != null ? range.toLowerCase() : "30d";
        long days = switch (normalizedRange) {
            case "7d" -> 7;
            case "90d" -> 90;
            case "1y", "365d" -> 365;
            default -> 30;
        };

        Instant from = Instant.now().minus(days, ChronoUnit.DAYS);
        List<PriceHistoryEntry> entries = repository
                .findByProductIdAndRecordedAtGreaterThanEqualOrderByRecordedAtAsc(productId, from);

        if (entries.isEmpty()) {
            entries = repository.findByProductIdOrderByRecordedAtAsc(productId);
        }

        List<PricePointDto> points = entries.stream()
                .map(e -> PricePointDto.builder()
                        .id(e.getId())
                        .productId(e.getProductId())
                        .productListingId(e.getProductListingId())
                        .retailerCode(e.getRetailerCode())
                        .retailerName(e.getRetailerName())
                        .price(e.getPrice())
                        .originalPrice(e.getOriginalPrice())
                        .isSampleData(e.getIsSampleData())
                        .recordedAt(e.getRecordedAt())
                        .build())
                .toList();

        if (points.isEmpty()) {
            return PriceHistorySummaryDto.builder()
                    .productId(productId)
                    .range(normalizedRange)
                    .trend("STABLE")
                    .containsSampleData(true)
                    .disclaimer("No price history observations recorded yet for this product.")
                    .points(points)
                    .build();
        }

        BigDecimal current = points.get(points.size() - 1).getPrice();
        BigDecimal first = points.get(0).getPrice();
        BigDecimal lowest = points.stream().map(PricePointDto::getPrice).min(BigDecimal::compareTo).orElse(current);
        BigDecimal highest = points.stream().map(PricePointDto::getPrice).max(BigDecimal::compareTo).orElse(current);
        BigDecimal sum = points.stream().map(PricePointDto::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(BigDecimal.valueOf(points.size()), 2, RoundingMode.HALF_UP);

        BigDecimal changePct = BigDecimal.ZERO;
        String trend = "STABLE";
        if (first.compareTo(BigDecimal.ZERO) > 0) {
            changePct = current.subtract(first)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(first, 2, RoundingMode.HALF_UP);
            if (changePct.compareTo(BigDecimal.valueOf(-1)) < 0) trend = "FALLING";
            else if (changePct.compareTo(BigDecimal.valueOf(1)) > 0) trend = "RISING";
        }

        boolean hasSample = points.stream().anyMatch(p -> Boolean.TRUE.equals(p.getIsSampleData()));

        return PriceHistorySummaryDto.builder()
                .productId(productId)
                .range(normalizedRange)
                .currentPrice(current)
                .lowestPrice(lowest)
                .highestPrice(highest)
                .averagePrice(avg)
                .priceChangePercent(changePct)
                .trend(trend)
                .containsSampleData(hasSample)
                .disclaimer("Demonstration / Sample Price History: Historical trend points marked as sample data are for demonstration unless produced by live observations.")
                .points(points)
                .build();
    }

    @Transactional
    public PriceHistoryEntry recordFromEvent(ProductPriceUpdatedEvent event) {
        return repository.save(PriceHistoryEntry.builder()
                .productId(event.getProductId())
                .productListingId(event.getProductListingId())
                .retailerCode(event.getRetailerCode())
                .retailerName(event.getRetailerName())
                .price(event.getNewPrice())
                .originalPrice(event.getOriginalPrice())
                .isSampleData(event.getIsSampleData() != null ? event.getIsSampleData() : true)
                .recordedAt(event.getOccurredAt() != null ? event.getOccurredAt() : Instant.now())
                .build());
    }
}
