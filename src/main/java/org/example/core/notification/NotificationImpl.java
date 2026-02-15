package org.example.core.notification;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Generic implementation of Notification interface.
 *
 * This is a flexible, channel-agnostic notification that stores
 * all channel-specific data in a metadata map.
 *
 * Use this when:
 * - You want a simple, unified notification structure
 * - Channel-specific fields aren't critical for type-safety
 *
 * For type-safe, channel-specific notifications, use:
 * - SlackNotification
 * - EmailNotification
 * - SmsNotification
 *
 */
public class NotificationImpl implements Notification {

    private final String message;
    private final Map<String, Object> metadata;

    private NotificationImpl(Builder builder) {
        this.message = builder.message;
        this.metadata = builder.metadata != null ? new HashMap<>(builder.metadata) : new HashMap<>();
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Map<String, Object> getMetadata() {
        return new HashMap<>(metadata); // Defensive copy
    }

    /**
     * Factory method to create notification from Map of parameters.
     * Expected keys: "message" (required), any other keys go to metadata.
     */
    public static NotificationImpl from(Map<String, Object> params) {
        Objects.requireNonNull(params, "Parameters cannot be null");

        String message = (String) params.get("message");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("'message' is required");
        }

        // All other params go to metadata
        Map<String, Object> metadata = new HashMap<>(params);
        metadata.remove("message");

        return builder()
                .message(message)
                .metadata(metadata)
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for flexible NotificationImpl construction
     */
    public static class Builder {
        private String message;
        private Map<String, Object> metadata;

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }

        public Builder addMetadata(String key, Object value) {
            if (this.metadata == null) {
                this.metadata = new HashMap<>();
            }
            this.metadata.put(key, value);
            return this;
        }

        public NotificationImpl build() {
            if (message == null || message.isBlank()) {
                throw new IllegalArgumentException("Message cannot be null or empty");
            }
            return new NotificationImpl(this);
        }
    }

    @Override
    public String toString() {
        return String.format("Notification {message='%s', metadata=%s}",
                message.length() > 50 ? message.substring(0, 47) + "..." : message,
                metadata.keySet());
    }
}
