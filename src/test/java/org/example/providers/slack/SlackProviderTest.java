package org.example.providers.slack;

import org.example.core.notification.Notification;
import org.example.core.notification.NotificationImpl;
import org.example.core.notification.response.NotificationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SlackProvider.
 * Uses a mock HTTP client to test provider logic without making real HTTP calls.
 */
class SlackProviderTest {

    private MockSlackHttpClient mockHttpClient;
    private SlackProvider provider;

    @BeforeEach
    void setUp() {
        mockHttpClient = new MockSlackHttpClient();
        provider = new SlackProvider(mockHttpClient);
    }

    @Test
    void getName_shouldReturnSlack() {
        // Then
        assertEquals("slack", provider.getName());
    }

    @Test
    void send_withValidNotification_shouldSucceed() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));

        Notification notification = NotificationImpl.builder()
                .message("Test message")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("slack", response.getProvider());
        assertNotNull(response.getMessageId());
        assertTrue(response.getMessageId().startsWith("slack-"));
    }

    @Test
    void send_withSlackNotification_shouldSucceed() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));

        SlackNotification notification = SlackNotification.builder()
                .message("Type-safe test")
                .webhookUrl("https://hooks.slack.com/test")
                .username("TestBot")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("slack", response.getProvider());
    }

    @Test
    void send_withoutWebhookUrl_shouldFail() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test message")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertTrue(response.isFailure());
        assertNotNull(response.getErrorMessage());
        assertTrue(response.getErrorMessage().contains("webhook_url"));
    }

    @Test
    void send_withBlankWebhookUrl_shouldFail() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("webhook_url", "   ")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("webhook_url"));
    }

    @Test
    void send_withHttpError_shouldFail() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(500, "Internal Server Error"));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorMessage());
        assertTrue(response.getErrorMessage().contains("500"));
    }

    @Test
    void send_withException_shouldReturnFailureResponse() {
        // Given
        mockHttpClient.setShouldThrowException(true);

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorMessage());
    }

    @Test
    void send_shouldBuildCorrectPayload() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));

        Notification notification = NotificationImpl.builder()
                .message("Hello World")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .addMetadata("username", "TestBot")
                .addMetadata("icon_emoji", ":robot_face:")
                .addMetadata("channel", "#testing")
                .build();

        // When
        provider.send(notification);

        // Then
        String payload = mockHttpClient.getLastPayload();
        assertNotNull(payload);
        assertTrue(payload.contains("\"text\":\"Hello World\""));
        assertTrue(payload.contains("\"username\":\"TestBot\""));
        assertTrue(payload.contains("\"icon_emoji\":\":robot_face:\""));
        assertTrue(payload.contains("\"channel\":\"#testing\""));
    }

    @Test
    void send_withOnlyMessage_shouldBuildMinimalPayload() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));

        Notification notification = NotificationImpl.builder()
                .message("Simple message")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .build();

        // When
        provider.send(notification);

        // Then
        String payload = mockHttpClient.getLastPayload();
        assertTrue(payload.contains("\"text\":\"Simple message\""));
        assertFalse(payload.contains("username"));
        assertFalse(payload.contains("icon_emoji"));
        assertFalse(payload.contains("channel"));
    }

    @Test
    void send_shouldEscapeJsonCharacters() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));

        Notification notification = NotificationImpl.builder()
                .message("Message with \"quotes\" and \n newlines")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .build();

        // When
        provider.send(notification);

        // Then
        String payload = mockHttpClient.getLastPayload();
        assertTrue(payload.contains("\\\"quotes\\\""));
        assertTrue(payload.contains("\\n"));
    }

    @Test
    void send_shouldCallHttpClientWithCorrectUrl() {
        // Given
        mockHttpClient.setNextResponse(new SlackHttpClient.SlackResponse(200, "ok"));
        String webhookUrl = "https://hooks.slack.com/services/T00/B00/XXX";

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("webhook_url", webhookUrl)
                .build();

        // When
        provider.send(notification);

        // Then
        assertEquals(webhookUrl, mockHttpClient.getLastUrl());
    }

    /**
     * Mock implementation of SlackHttpClient for testing.
     */
    static class MockSlackHttpClient extends SlackHttpClient {
        private SlackResponse nextResponse;
        private boolean shouldThrowException = false;
        private String lastUrl;
        private String lastPayload;

        public void setNextResponse(SlackResponse response) {
            this.nextResponse = response;
        }

        public void setShouldThrowException(boolean shouldThrow) {
            this.shouldThrowException = shouldThrow;
        }

        public String getLastUrl() {
            return lastUrl;
        }

        public String getLastPayload() {
            return lastPayload;
        }

        @Override
        public SlackResponse post(String webhookUrl, String jsonPayload) {
            this.lastUrl = webhookUrl;
            this.lastPayload = jsonPayload;

            if (shouldThrowException) {
                throw new RuntimeException("Simulated HTTP exception");
            }

            return nextResponse != null ? nextResponse : new SlackResponse(200, "ok");
        }
    }
}