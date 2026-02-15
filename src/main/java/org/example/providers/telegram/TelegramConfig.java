package org.example.providers.telegram;

/**
 * Configuration for Telegram provider.
 * Loads credentials from environment variables for security.
 * Required environment variables:
 * - TELEGRAM_BOT_TOKEN: Bot token from @BotFather
 * Optional environment variables:
 * - TELEGRAM_DEFAULT_CHAT_ID: Default chat ID for notifications
 */
public class TelegramConfig {

    private final String botToken;
    private final String defaultChatId;

    private TelegramConfig(Builder builder) {
        this.botToken = builder.botToken;
        this.defaultChatId = builder.defaultChatId;
    }

    /**
     * Loads configuration from environment variables.
     *
     * @return config loaded from environment
     * @throws IllegalStateException if TELEGRAM_BOT_TOKEN is not set
     */
    public static TelegramConfig fromEnvironment() {
        String token = System.getenv("TELEGRAM_BOT_TOKEN");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "TELEGRAM_BOT_TOKEN environment variable not set. " +
                            "Get your token from @BotFather in Telegram."
            );
        }

        String chatId = System.getenv("TELEGRAM_DEFAULT_CHAT_ID");

        return builder()
                .botToken(token)
                .defaultChatId(chatId)
                .build();
    }

    public String getBotToken() {
        return botToken;
    }

    public String getDefaultChatId() {
        return defaultChatId;
    }

    public boolean hasDefaultChatId() {
        return defaultChatId != null && !defaultChatId.isBlank();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String botToken;
        private String defaultChatId;

        public Builder botToken(String botToken) {
            this.botToken = botToken;
            return this;
        }

        public Builder defaultChatId(String defaultChatId) {
            this.defaultChatId = defaultChatId;
            return this;
        }

        public TelegramConfig build() {
            if (botToken == null || botToken.isBlank()) {
                throw new IllegalArgumentException("Bot token is required");
            }
            return new TelegramConfig(this);
        }
    }
}