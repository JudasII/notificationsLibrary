package org.example.providers.slack;

import org.example.core.notification.Notification;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SlackNotification implements Notification {

    private final String message;
    private final String webhookUrl;
    private final String username;
    private final String iconEmoji;
    private final String channel;

    private SlackNotification(Builder builder) {
        this.message = builder.message;
        this.webhookUrl = builder.webhookUrl;
        this.username = builder.username;
        this.iconEmoji = builder.iconEmoji;
        this.channel = builder.channel;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Map<String, Object> getMetadata() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("webhook_url", webhookUrl);
        if (username != null) metadata.put("username", username);
        if (iconEmoji != null) metadata.put("icon_emoji", iconEmoji);
        if (channel != null) metadata.put("channel", channel);
        return metadata;
    }

    // Type-safe getters
    public String getWebhookUrl() {
        return webhookUrl;
    }

    public String getUsername() {
        return username;
    }

    public String getIconEmoji() {
        return iconEmoji;
    }

    public String getChannel() {
        return channel;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for SlackNotification
     */
    public static class Builder {
        private String message;
        private String webhookUrl;
        private String username;
        private String iconEmoji;
        private String channel;

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder webhookUrl(String webhookUrl) {
            this.webhookUrl = webhookUrl;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder iconEmoji(String iconEmoji) {
            this.iconEmoji = iconEmoji;
            return this;
        }

        public Builder channel(String channel) {
            this.channel = channel;
            return this;
        }

        public SlackNotification build() {
            Objects.requireNonNull(message, "Message cannot be null");
            if (message.isBlank()) {
                throw new IllegalArgumentException("Message cannot be empty");
            }
            Objects.requireNonNull(webhookUrl, "Webhook URL cannot be null");
            if (webhookUrl.isBlank()) {
                throw new IllegalArgumentException("Webhook URL cannot be empty");
            }

            return new SlackNotification(this);
        }
    }

    @Override
    public String toString() {
        return String.format("SlackNotification{message='%s', webhookUrl='***', username='%s', channel='%s'}",
                message.length() > 30 ? message.substring(0, 27) + "..." : message,
                username,
                channel);
    }
}
