package org.example.providers.telegram;

import org.example.core.notification.Notification;
import org.example.core.notification.NotificationImpl;
import org.example.core.notification.response.NotificationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TelegramProviderTest {

    private MockTelegramHttpClient mockHttpClient;
    private TelegramProvider provider;
    private TelegramConfig config;

    @BeforeEach
    void setUp() {
        mockHttpClient = new MockTelegramHttpClient();
        config = TelegramConfig.builder()
                .botToken("test-token")
                .defaultChatId("123456789")
                .build();
        provider = new TelegramProvider(mockHttpClient, config);
    }

    @Test
    void getName_shouldReturnTelegram() {
        assertEquals("telegram", provider.getName());
    }

    @Test
    void send_withValidNotification_shouldSucceed() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.success(456));

        Notification notification = NotificationImpl.builder()
                .message("Test message")
                .addMetadata("chat_id", "123456789")
                .build();

        NotificationResponse response = provider.send(notification);

        assertTrue(response.isSuccess());
        assertEquals("telegram", response.getProvider());
        assertNotNull(response.getMessageId());
        assertTrue(response.getMessageId().startsWith("telegram-"));
    }

    @Test
    void send_withTelegramNotification_shouldSucceed() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.success(456));

        TelegramNotification notification = TelegramNotification.builder()
                .message("Type-safe test")
                .chatId("123456789")
                .build();

        NotificationResponse response = provider.send(notification);

        assertTrue(response.isSuccess());
    }

    @Test
    void send_withoutChatId_shouldUseDefault() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.success(456));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .build();

        NotificationResponse response = provider.send(notification);

        assertTrue(response.isSuccess());
        assertEquals("123456789", mockHttpClient.getLastChatId());
    }

    @Test
    void send_withoutChatIdAndNoDefault_shouldFail() {
        TelegramConfig configNoDefault = TelegramConfig.builder()
                .botToken("test-token")
                .build();
        TelegramProvider providerNoDefault = new TelegramProvider(mockHttpClient, configNoDefault);

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .build();

        NotificationResponse response = providerNoDefault.send(notification);

        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("chat_id"));
    }

    @Test
    void send_withParseMode_shouldPassToClient() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.success(456));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("chat_id", "123456789")
                .addMetadata("parse_mode", "Markdown")
                .build();

        provider.send(notification);

        assertEquals("Markdown", mockHttpClient.getLastParseMode());
    }

    @Test
    void send_withDisableNotification_shouldPassToClient() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.success(456));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("chat_id", "123456789")
                .addMetadata("disable_notification", true)
                .build();

        provider.send(notification);

        assertEquals(true, mockHttpClient.getLastDisableNotification());
    }

    @Test
    void send_withApiError_shouldFail() {
        mockHttpClient.setNextResponse(TelegramHttpClient.TelegramResponse.error(400, "Bad Request: chat not found"));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("chat_id", "invalid")
                .build();

        NotificationResponse response = provider.send(notification);

        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("400"));
        assertTrue(response.getErrorMessage().contains("chat not found"));
    }

    @Test
    void send_withException_shouldReturnFailureResponse() {
        mockHttpClient.setShouldThrowException(true);

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("chat_id", "123456789")
                .build();

        NotificationResponse response = provider.send(notification);

        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorMessage());
    }

    static class MockTelegramHttpClient extends TelegramHttpClient {
        private TelegramResponse nextResponse;
        private boolean shouldThrowException = false;
        private String lastChatId;
        private String lastText;
        private String lastParseMode;
        private Boolean lastDisableNotification;

        public MockTelegramHttpClient() {
            super("mock-token");
        }

        public void setNextResponse(TelegramResponse response) {
            this.nextResponse = response;
        }

        public void setShouldThrowException(boolean shouldThrow) {
            this.shouldThrowException = shouldThrow;
        }

        public String getLastChatId() {
            return lastChatId;
        }

        public String getLastText() {
            return lastText;
        }

        public String getLastParseMode() {
            return lastParseMode;
        }

        public Boolean getLastDisableNotification() {
            return lastDisableNotification;
        }

        @Override
        public TelegramResponse sendMessage(String chatId, String text, String parseMode, Boolean disableNotification) {
            this.lastChatId = chatId;
            this.lastText = text;
            this.lastParseMode = parseMode;
            this.lastDisableNotification = disableNotification;

            if (shouldThrowException) {
                throw new RuntimeException("Simulated exception");
            }

            return nextResponse != null ? nextResponse : TelegramResponse.success(123);
        }
    }
}