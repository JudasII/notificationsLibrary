package org.example.providers.telegram;

import org.example.core.notification.Notification;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Type-safe notification for Telegram.
 *
 * Example:
 * <pre>
 * TelegramNotification notification = TelegramNotification.builder()
 *     .message("Hello from Java!")
 *     .chatId("123456789")
 *     .parseMode("Markdown")
 *     .build();
 * </pre>
 */
public class TelegramNotification implements Notification {

    private final String message;
    private final String chatId;
    private final String parseMode;
    private final Boolean disableNotification;

    private TelegramNotification(Builder builder) {
        this.message = builder.message;
        this.chatId = builder.chatId;
        this.parseMode = builder.parseMode;
        this.disableNotification = builder.disableNotification;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Map<String, Object> getMetadata() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("chat_id", chatId);
        if (parseMode != null) metadata.put("parse_mode", parseMode);
        if (disableNotification != null) metadata.put("disable_notification", disableNotification);
        return metadata;
    }

    // Type-safe getters
    public String getChatId() {
        return chatId;
    }

    public String getParseMode() {
        return parseMode;
    }

    public Boolean getDisableNotification() {
        return disableNotification;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String message;
        private String chatId;
        private String parseMode;
        private Boolean disableNotification;

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder chatId(String chatId) {
            this.chatId = chatId;
            return this;
        }

        public Builder parseMode(String parseMode) {
            this.parseMode = parseMode;
            return this;
        }

        public Builder markdown() {
            this.parseMode = "Markdown";
            return this;
        }

        public Builder html() {
            this.parseMode = "HTML";
            return this;
        }

        public Builder disableNotification(boolean disable) {
            this.disableNotification = disable;
            return this;
        }

        public Builder silent() {
            this.disableNotification = true;
            return this;
        }

        public TelegramNotification build() {
            Objects.requireNonNull(message, "Message cannot be null");
            if (message.isBlank()) {
                throw new IllegalArgumentException("Message cannot be empty");
            }

            Objects.requireNonNull(chatId, "Chat ID cannot be null");
            if (chatId.isBlank()) {
                throw new IllegalArgumentException("Chat ID cannot be empty");
            }

            return new TelegramNotification(this);
        }
    }

    @Override
    public String toString() {
        return String.format("TelegramNotification{chatId='%s', message='%s'}",
                chatId,
                message.length() > 30 ? message.substring(0, 27) + "..." : message);
    }
}