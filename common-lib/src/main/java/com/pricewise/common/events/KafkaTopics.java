package com.pricewise.common.events;

public final class KafkaTopics {
    private KafkaTopics() {}

    public static final String PRODUCT_PRICE_UPDATED = "pricewise.product-price-updated";
    public static final String PRODUCT_LISTING_UPDATED = "pricewise.product-listing-updated";
    public static final String PRICE_DROP_DETECTED = "pricewise.price-drop-detected";
    public static final String PRICE_ALERT_TRIGGERED = "pricewise.price-alert-triggered";
    public static final String NOTIFICATION_REQUESTED = "pricewise.notification-requested";
}
