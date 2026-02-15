package org.example.providers.telegram;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TelegramNotificationTest {

    @Test
    void builder_withRequiredFields_shouldCreateNotification() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test message")
                .chatId("123456789")
                .build();

        assertNotNull(notification);
        assertEquals("Test message", notification.getMessage());
        assertEquals("123456789", notification.getChatId());
    }

    @Test
    void builder_withAllFields_shouldCreateNotification() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .parseMode("Markdown")
                .disableNotification(true)
                .build();

        assertEquals("Test", notification.getMessage());
        assertEquals("123456789", notification.getChatId());
        assertEquals("Markdown", notification.getParseMode());
        assertTrue(notification.getDisableNotification());
    }

    @Test
    void builder_withoutMessage_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
                TelegramNotification.builder()
                        .chatId("123456789")
                        .build()
        );
    }

    @Test
    void builder_withEmptyMessage_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                TelegramNotification.builder()
                        .message("")
                        .chatId("123456789")
                        .build()
        );
    }

    @Test
    void builder_withoutChatId_shouldThrowException() {
        assertThrows(NullPointerException.class, () ->
                TelegramNotification.builder()
                        .message("Test")
                        .build()
        );
    }

    @Test
    void builder_withBlankChatId_shouldThrowException() {
        assertThrows(IllegalArgumentException.class, () ->
                TelegramNotification.builder()
                        .message("Test")
                        .chatId("   ")
                        .build()
        );
    }

    @Test
    void markdown_shouldSetParseMode() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .markdown()
                .build();

        assertEquals("Markdown", notification.getParseMode());
    }

    @Test
    void html_shouldSetParseMode() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .html()
                .build();

        assertEquals("HTML", notification.getParseMode());
    }

    @Test
    void silent_shouldSetDisableNotification() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .silent()
                .build();

        assertTrue(notification.getDisableNotification());
    }

    @Test
    void getMetadata_shouldIncludeAllFields() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .parseMode("Markdown")
                .disableNotification(true)
                .build();

        Map<String, Object> metadata = notification.getMetadata();

        assertEquals("123456789", metadata.get("chat_id"));
        assertEquals("Markdown", metadata.get("parse_mode"));
        assertEquals(true, metadata.get("disable_notification"));
    }

    @Test
    void getMetadata_withOnlyRequiredFields_shouldNotIncludeNulls() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .build();

        Map<String, Object> metadata = notification.getMetadata();

        assertTrue(metadata.containsKey("chat_id"));
        assertFalse(metadata.containsKey("parse_mode"));
        assertFalse(metadata.containsKey("disable_notification"));
    }

    @Test
    void toString_shouldIncludeBasicInfo() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test message")
                .chatId("123456789")
                .build();

        String result = notification.toString();

        assertTrue(result.contains("123456789"));
        assertTrue(result.contains("Test message"));
    }

    @Test
    void builder_allowsMethodChaining() {
        TelegramNotification notification = TelegramNotification.builder()
                .message("Test")
                .chatId("123456789")
                .markdown()
                .silent()
                .build();

        assertNotNull(notification);
        assertEquals("Markdown", notification.getParseMode());
        assertTrue(notification.getDisableNotification());
    }
}