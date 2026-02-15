package org.example.core.notification.response;

import java.time.Instant;
import java.util.Optional;

/**
 * Interface representing the response after attempting to send a notification.
 * This interface defines the contract for all notification responses,
 * regardless of the provider or channel.
 * Implementations should provide:
 * - Provider name
 * - Success/failure status
 * - Message ID (if successful)
 * - Error details (if failed)
 */
public interface NotificationResponse {

    /**
     * Returns the name of the provider that sent this notification.
     *
     * @return provider name (e.g., "slack", "email", "sms")
     */
    String getProvider();

    /**
     * Returns the status of the notification send attempt.
     *
     * @return status (SUCCESS or FAILED)
     */
    Status getStatus();

    /**
     * Returns the unique message ID from the provider (if successful).
     *
     * @return message ID, or null if failed
     */
    String getMessageId();

    /**
     * Returns the error message if the send failed.
     *
     * @return error message, or null if successful
     */
    String getErrorMessage();

    /**
     * Returns the timestamp when the response was created.
     *
     * @return response timestamp
     */
    Instant getTimestamp();

    /**
     * Convenience method to check if the notification was sent successfully.
     *
     * @return true if status is SUCCESS
     */
    default boolean isSuccess() {
        return getStatus() == Status.SUCCESS;
    }

    /**
     * Convenience method to check if the notification failed.
     *
     * @return true if status is FAILED
     */
    default boolean isFailure() {
        return getStatus() == Status.FAILED;
    }

    /**
     * Returns the error message as an Optional.
     *
     * @return Optional containing error message, or empty if none
     */
    default Optional<String> getError() {
        return Optional.ofNullable(getErrorMessage());
    }

    /**
     * Response status enum
     */
    enum Status {
        SUCCESS,
        FAILED
    }
}

