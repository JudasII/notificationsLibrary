package org.example.core.notification;

import java.util.Map;
/**
 * Base interface for all notification types.
 * This interface defines the contract that all notification implementations
 * must follow, regardless of the channel (Email, SMS, Slack, etc.).
 * Design Decision: Interface-based approach for type-safety and extensibility.
 * Each channel can have its own implementation with channel-specific fields.
 */
public interface Notification {

    /**
     * Returns the main message content to be sent.
     * This is the only truly universal field across all channels.
     *
     * @return the notification message
     */
    String getMessage();

    /**
     * Returns channel-specific metadata.
     *
     * Examples:
     * - Slack: webhook_url, username, icon_emoji, channel
     * - Email: to, from, subject, cc, bcc
     * - SMS: phone_number, sender_id
     *
     * @return metadata map with channel-specific configuration
     */
    Map<String, Object> getMetadata();

    /**
     * Convenience method to get metadata value as String.
     *
     * @param key metadata key
     * @return value as String, or null if not present
     */
    default String getMetadataAsString(String key) {
        Object value = getMetadata().get(key);
        return value != null ? value.toString() : null;
    }
}
