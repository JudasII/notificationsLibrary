package org.example.providers.telegram;

import org.example.core.notification.Notification;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.core.notification.response.NotificationResponseImpl;

/**
 * Telegram notification provider using Bot API.
 *
 * Sends messages via Telegram Bot API (REAL HTTP requests).
 *
 * Required metadata:
 * - chat_id: Telegram chat ID to send message to
 *
 * Optional metadata:
 * - parse_mode: "Markdown" or "HTML" for formatted text
 * - disable_notification: true for silent notifications
 *
 * Configuration:
 * Set environment variable TELEGRAM_BOT_TOKEN with your bot token from @BotFather
 */
public class TelegramProvider implements NotificationProvider<Notification> {

    private static final String PROVIDER_NAME = "telegram";
    private final TelegramHttpClient httpClient;
    private final TelegramConfig config;

    /**
     * Creates provider loading config from environment variables.
     */
    public TelegramProvider() {
        this.config = TelegramConfig.fromEnvironment();
        this.httpClient = new TelegramHttpClient(config.getBotToken());
    }

    /**
     * Constructor for dependency injection (testing).
     */
    public TelegramProvider(TelegramHttpClient httpClient, TelegramConfig config) {
        this.httpClient = httpClient;
        this.config = config;
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public NotificationResponse send(Notification notification) {
        try {
            // 1. Get chat_id (from metadata or default)
            String chatId = notification.getMetadataAsString("chat_id");
            if (chatId == null || chatId.isBlank()) {
                // Try default from config
                if (config.hasDefaultChatId()) {
                    chatId = config.getDefaultChatId();
                } else {
                    return NotificationResponseImpl.failure(PROVIDER_NAME,
                            "Missing 'chat_id'. Set it in metadata or TELEGRAM_DEFAULT_CHAT_ID env var");
                }
            }

            // 2. Get optional parameters
            String parseMode = notification.getMetadataAsString("parse_mode");
            Boolean disableNotification = getBooleanMetadata(notification, "disable_notification");

            // 3. Send via Telegram API (REAL HTTP REQUEST)
            TelegramHttpClient.TelegramResponse response = httpClient.sendMessage(
                    chatId,
                    notification.getMessage(),
                    parseMode,
                    disableNotification
            );

            // 4. Handle response
            if (response.isOk()) {
                String messageId = "telegram-" + response.getMessageId();
                return NotificationResponseImpl.success(PROVIDER_NAME, messageId);
            } else {
                String error = String.format("Telegram API error %d: %s",
                        response.getErrorCode(),
                        response.getErrorDescription());
                return NotificationResponseImpl.failure(PROVIDER_NAME, error);
            }

        } catch (Exception e) {
            return NotificationResponseImpl.failure(PROVIDER_NAME,
                    "Error sending notification: " + e.getMessage());
        }
    }

    /**
     * Type-safe send method for TelegramNotification.
     */
    public NotificationResponse send(TelegramNotification notification) {
        return send((Notification) notification);
    }

    private Boolean getBooleanMetadata(Notification notification, String key) {
        Object value = notification.getMetadata().get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return null;
    }
}