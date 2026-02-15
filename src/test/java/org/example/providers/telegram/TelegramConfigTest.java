package org.example.providers.telegram;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TelegramConfigTest {

    @Test
    void builder_withBotToken_shouldCreateConfig() {
        TelegramConfig config = TelegramConfig.builder()
                .botToken("123456:ABC-DEF")
                .build();

        assertNotNull(config);
        assertEquals("123456:ABC-DEF", config.getBotToken());
        assertFalse(config.hasDefaultChatId());
    }

    @Test
    void builder_withAllFields_shouldCreateConfig() {
        TelegramConfig config = TelegramConfig.builder()
                .botToken("123456:ABC-DEF")
                .defaultChatId("123456789")
                .build();

        assertEquals("123456:ABC-DEF", config.getBotToken());
        assertEquals("123456789", config.getDefaultChatId());
        assertTrue(config.hasDefaultChatId());
    }

    @Test
    void builder_withoutBotToken_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                TelegramConfig.builder()
                        .defaultChatId("123456789")
                        .build()
        );
    }

    @Test
    void builder_withBlankBotToken_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                TelegramConfig.builder()
                        .botToken("   ")
                        .build()
        );
    }

    @Test
    void hasDefaultChatId_withChatId_shouldReturnTrue() {
        TelegramConfig config = TelegramConfig.builder()
                .botToken("123456:ABC-DEF")
                .defaultChatId("123456789")
                .build();

        assertTrue(config.hasDefaultChatId());
    }

    @Test
    void hasDefaultChatId_withoutChatId_shouldReturnFalse() {
        TelegramConfig config = TelegramConfig.builder()
                .botToken("123456:ABC-DEF")
                .build();

        assertFalse(config.hasDefaultChatId());
    }

    @Test
    void hasDefaultChatId_withBlankChatId_shouldReturnFalse() {
        TelegramConfig config = TelegramConfig.builder()
                .botToken("123456:ABC-DEF")
                .defaultChatId("   ")
                .build();

        assertFalse(config.hasDefaultChatId());
    }
}