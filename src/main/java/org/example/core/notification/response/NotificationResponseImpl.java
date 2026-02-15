package org.example.core.notification.response;

import java.time.Instant;
import java.util.Objects;

/**
 * Generic implementation of NotificationResponse interface.
 * <NotificationResponse, provider=Slack, status=Success>
 * This is the default implementation used by most providers.
 * Providers can create their own response implementations if they need
 * additional fields (e.g., SlackResponse with thread_ts, channel_id).
 */
public class NotificationResponseImpl implements NotificationResponse{


    private final String provider;
    private final Status status;
    private final String messageId;
    private final String errorMessage;
    private final Instant timestamp;

    private NotificationResponseImpl(Builder builder) {
        this.provider = builder.provider;
        this.status = builder.status;
        this.messageId = builder.messageId;
        this.errorMessage = builder.errorMessage;
        this.timestamp = builder.timestamp != null ? builder.timestamp : Instant.now();
    }

    @Override
    public String getProvider() {
        return provider;
    }

    @Override
    public Status getStatus() {
        return status;
    }

    @Override
    public String getMessageId() {
        return messageId;
    }

    @Override
    public String getErrorMessage() {
        return errorMessage;
    }

    @Override
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Factory method for successful responses
     */
    public static NotificationResponseImpl success(String provider, String messageId) {
        return builder()
                .provider(provider)
                .status(Status.SUCCESS)
                .messageId(messageId)
                .build();
    }

    /**
     * Factory method for failed responses
     */
    public static NotificationResponseImpl failure(String provider, String errorMessage) {
        return builder()
                .provider(provider)
                .status(Status.FAILED)
                .errorMessage(errorMessage)
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for NotificationResponseImpl
     */
    public static class Builder {
        private String provider;
        private Status status;
        private String messageId;
        private String errorMessage;
        private Instant timestamp;

        public Builder provider(String provider) {
            this.provider = provider;
            return this;
        }

        public Builder status(Status status) {
            this.status = status;
            return this;
        }

        public Builder messageId(String messageId) {
            this.messageId = messageId;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public NotificationResponseImpl build() {
            Objects.requireNonNull(provider, "Provider cannot be null");
            Objects.requireNonNull(status, "Status cannot be null");
            return new NotificationResponseImpl(this);
        }
    }

    /**
     * <NotificationResponse, provider=Slack, status=Success>
     */
    @Override
    public String toString() {
        return String.format("<NotificationResponse, provider=%s, status=%s>",
                provider,
                status == Status.SUCCESS ? "Success" : "Failed");
    }
}
