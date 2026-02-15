package org.example.core.notification.provider;

import org.example.core.notification.Notification;
import org.example.core.notification.response.NotificationResponse;

/**
 * Core abstraction for all notification providers.
 *
 * Inspired by Python's notifiers library, this interface defines
 * the contract that all providers (Slack, Email, SMS, etc.) must implement.
 *
 * Design Pattern: Strategy Pattern
 * Each provider is a different strategy for sending notifications.
 *
 * Type Parameter T: The specific notification type this provider handles.
 * This provides compile-time type safety.
 *
 * Examples:
 * - NotificationProvider<SlackNotification> for Slack
 * - NotificationProvider<EmailNotification> for Email
 * - NotificationProvider<Notification> for generic providers
 *
 * @param <T> the type of notification this provider handles
 */
public interface NotificationProvider<T extends Notification> {

    /**
     * Returns the unique identifier for this provider.
     * Used for registration and lookup in the Notifiers facade.
     *
     * @return provider name (e.g., "slack", "email", "sms")
     */
    String getName();

    /**
     * Sends a notification using this provider's specific implementation.
     *
     * @param notification the notification to send
     * @return response indicating success/failure and metadata
     */
    NotificationResponse send(T notification);
}
