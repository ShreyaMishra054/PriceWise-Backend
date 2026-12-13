package com.pricewise.notification.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.exception.UnauthorizedException;
import com.pricewise.common.security.JwtUtil;
import com.pricewise.notification.dto.PriceAlertRequest;
import com.pricewise.notification.entity.NotificationEntry;
import com.pricewise.notification.entity.PriceAlert;
import com.pricewise.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Value("${pricewise.jwt.secret:PriceWiseSuperSecretKeyForJwtSigning2026MustBeAtLeast64BytesLong!}")
    private String jwtSecret;

    @GetMapping("/api/alerts")
    public ResponseEntity<ApiResponse<List<PriceAlert>>> getAlerts(HttpServletRequest request) {
        UserContext user = resolveUser(request);
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUserAlerts(user.userId())));
    }

    @PostMapping("/api/alerts")
    public ResponseEntity<ApiResponse<PriceAlert>> createAlert(
            HttpServletRequest request,
            @Valid @RequestBody PriceAlertRequest body) {
        UserContext user = resolveUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(notificationService.createAlert(user.userId(), user.email(), body),
                        "Price alert created"));
    }

    @DeleteMapping("/api/alerts/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(
            HttpServletRequest request,
            @PathVariable Long id) {
        UserContext user = resolveUser(request);
        notificationService.deleteAlert(user.userId(), id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Price alert removed"));
    }

    @GetMapping("/api/notifications")
    public ResponseEntity<ApiResponse<List<NotificationEntry>>> getNotifications(HttpServletRequest request) {
        UserContext user = resolveUser(request);
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUserNotifications(user.userId())));
    }

    @PatchMapping("/api/notifications/{id}/read")
    public ResponseEntity<ApiResponse<NotificationEntry>> markRead(
            HttpServletRequest request,
            @PathVariable Long id) {
        UserContext user = resolveUser(request);
        return ResponseEntity.ok(ApiResponse.ok(notificationService.markAsRead(user.userId(), id)));
    }

    private UserContext resolveUser(HttpServletRequest request) {
        String headerId = request.getHeader("X-User-Id");
        String headerEmail = request.getHeader("X-User-Email");
        if (headerId != null && headerEmail != null) {
            return new UserContext(Long.valueOf(headerId), headerEmail);
        }
        String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith("Bearer ")) {
            JwtUtil jwtUtil = new JwtUtil(jwtSecret, 86400000L);
            String token = auth.substring(7);
            if (jwtUtil.validateToken(token)) {
                return new UserContext(jwtUtil.extractUserId(token), jwtUtil.extractEmail(token));
            }
        }
        throw new UnauthorizedException("Authentication required");
    }

    private record UserContext(Long userId, String email) {}
}
