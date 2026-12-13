package com.pricewise.notification.service;

import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.NotificationRequestedEvent;
import com.pricewise.common.events.PriceAlertTriggeredEvent;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.common.exception.ResourceNotFoundException;
import com.pricewise.notification.dto.PriceAlertRequest;
import com.pricewise.notification.entity.NotificationEntry;
import com.pricewise.notification.entity.PriceAlert;
import com.pricewise.notification.repository.NotificationRepository;
import com.pricewise.notification.repository.PriceAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final PriceAlertRepository alertRepository;
    private final NotificationRepository notificationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Transactional(readOnly = true)
    public List<PriceAlert> getUserAlerts(Long userId) {
        return alertRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public PriceAlert createAlert(Long userId, String userEmail, PriceAlertRequest request) {
        PriceAlert alert = alertRepository.save(PriceAlert.builder()
                .userId(userId)
                .userEmail(userEmail)
                .productId(request.getProductId())
                .productName(request.getProductName().trim())
                .targetPrice(request.getTargetPrice())
                .currentPrice(request.getCurrentPrice())
                .status("ACTIVE")
                .build());

        if (request.getCurrentPrice() != null
                && request.getCurrentPrice().compareTo(request.getTargetPrice()) <= 0) {
            triggerAlert(alert, request.getCurrentPrice(), "Current Best Offer",
                    "IMMEDIATE-" + alert.getId() + "-" + request.getCurrentPrice());
        }
        return alert;
    }

    @Transactional
    public void deleteAlert(Long userId, Long alertId) {
        PriceAlert alert = alertRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Price alert not found"));
        alertRepository.delete(alert);
    }

    @Transactional(readOnly = true)
    public List<NotificationEntry> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public NotificationEntry markAsRead(Long userId, Long notificationId) {
        NotificationEntry entry = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        entry.setIsRead(true);
        return notificationRepository.save(entry);
    }

    @Transactional
    public int handlePriceUpdate(ProductPriceUpdatedEvent event) {
        BigDecimal effectivePrice = event.getNewPrice();
        if (effectivePrice == null) return 0;

        List<PriceAlert> activeAlerts = alertRepository.findByProductIdAndStatus(event.getProductId(), "ACTIVE");
        int triggeredCount = 0;

        for (PriceAlert alert : activeAlerts) {
            alert.setCurrentPrice(effectivePrice);
            if (effectivePrice.compareTo(alert.getTargetPrice()) <= 0) {
                String eventKey = "ALERT-" + alert.getId() + "-" +
                        (event.getEventId() != null ? event.getEventId() : UUID.randomUUID().toString());
                if (triggerAlert(alert, effectivePrice, event.getRetailerName(), eventKey)) {
                    triggeredCount++;
                }
            } else {
                alertRepository.save(alert);
            }
        }
        return triggeredCount;
    }

    private boolean triggerAlert(PriceAlert alert, BigDecimal currentPrice, String retailerName, String eventKey) {
        if (notificationRepository.existsByEventKey(eventKey)) {
            log.info("Skipping duplicate alert notification for eventKey {}", eventKey);
            return false;
        }

        Instant now = Instant.now();
        alert.setStatus("TRIGGERED");
        alert.setLastTriggeredPrice(currentPrice);
        alert.setLastTriggeredAt(now);
        alertRepository.save(alert);

        String title = "Price Target Reached: " + alert.getProductName();
        String message = String.format("%s is now available for Rs. %s on %s (your target: Rs. %s).",
                alert.getProductName(), currentPrice.toPlainString(),
                retailerName != null ? retailerName : "a tracked retailer",
                alert.getTargetPrice().toPlainString());

        notificationRepository.save(NotificationEntry.builder()
                .userId(alert.getUserId())
                .alertId(alert.getId())
                .productId(alert.getProductId())
                .title(title)
                .message(message)
                .eventKey(eventKey)
                .channel("IN_APP")
                .isRead(false)
                .build());

        publishAlertEvents(alert, currentPrice, retailerName, title, message, now);
        sendEmailIfConfigured(alert.getUserEmail(), title, message);
        return true;
    }

    private void publishAlertEvents(PriceAlert alert, BigDecimal currentPrice, String retailerName,
                                    String title, String message, Instant now) {
        try {
            kafkaTemplate.send(KafkaTopics.PRICE_ALERT_TRIGGERED, String.valueOf(alert.getId()),
                    PriceAlertTriggeredEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .alertId(alert.getId())
                            .userId(alert.getUserId())
                            .userEmail(alert.getUserEmail())
                            .productId(alert.getProductId())
                            .productName(alert.getProductName())
                            .targetPrice(alert.getTargetPrice())
                            .currentPrice(currentPrice)
                            .retailerName(retailerName)
                            .occurredAt(now)
                            .build());

            kafkaTemplate.send(KafkaTopics.NOTIFICATION_REQUESTED, String.valueOf(alert.getUserId()),
                    NotificationRequestedEvent.builder()
                            .eventId(UUID.randomUUID().toString())
                            .userId(alert.getUserId())
                            .userEmail(alert.getUserEmail())
                            .productId(alert.getProductId())
                            .title(title)
                            .message(message)
                            .channel("EMAIL")
                            .occurredAt(now)
                            .build());
        } catch (Exception ex) {
            log.warn("Kafka publish skipped while triggering alert {}: {}", alert.getId(), ex.getMessage());
        }
    }

    private void sendEmailIfConfigured(String to, String subject, String body) {
        if (mailSender == null || mailUsername == null || mailUsername.isBlank()) {
            log.info("Email delivery skipped (SMTP not configured). Notification stored in-app for {}", to);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception ex) {
            log.warn("Email delivery failed for {}: {}", to, ex.getMessage());
        }
    }
}
