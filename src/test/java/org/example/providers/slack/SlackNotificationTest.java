package org.example.providers.slack;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SlackNotification.
 * Tests type-safe builder, validation, and metadata conversion.
 */
class SlackNotificationTest {

    @Test
    void builder_withRequiredFields_shouldCreateNotification() {
        // When
        SlackNotification notification = SlackNotification.builder()
                .message("Test message")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .build();

        // Then
        assertNotNull(notification);
        assertEquals("Test message", notification.getMessage());
        assertEquals("https://hooks.slack.com/services/T00/B00/XXX", notification.getWebhookUrl());
    }

    @Test
    void builder_withAllFields_shouldCreateNotification() {
        // When
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .username("TestBot")
                .iconEmoji(":robot_face:")
                .channel("#testing")
                .build();

        // Then
        assertEquals("Test", notification.getMessage());
        assertEquals("https://hooks.slack.com/services/T00/B00/XXX", notification.getWebhookUrl());
        assertEquals("TestBot", notification.getUsername());
        assertEquals(":robot_face:", notification.getIconEmoji());
        assertEquals("#testing", notification.getChannel());
    }

    @Test
    void builder_withoutMessage_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                SlackNotification.builder()
                        .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                        .build()
        );
    }

    @Test
    void builder_withEmptyMessage_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                SlackNotification.builder()
                        .message("")
                        .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                        .build()
        );
    }

    @Test
    void builder_withoutWebhookUrl_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                SlackNotification.builder()
                        .message("Test")
                        .build()
        );
    }

    @Test
    void builder_withEmptyWebhookUrl_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                SlackNotification.builder()
                        .message("Test")
                        .webhookUrl("")
                        .build()
        );
    }

    @Test
    void builder_withBlankWebhookUrl_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                SlackNotification.builder()
                        .message("Test")
                        .webhookUrl("   ")
                        .build()
        );
    }

    @Test
    void getMetadata_shouldIncludeWebhookUrl() {
        // Given
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .build();

        // When
        Map<String, Object> metadata = notification.getMetadata();

        // Then
        assertEquals("https://hooks.slack.com/services/T00/B00/XXX", metadata.get("webhook_url"));
    }

    @Test
    void getMetadata_shouldIncludeOptionalFields() {
        // Given
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .username("Bot")
                .iconEmoji(":ghost:")
                .channel("#random")
                .build();

        // When
        Map<String, Object> metadata = notification.getMetadata();

        // Then
        assertEquals("Bot", metadata.get("username"));
        assertEquals(":ghost:", metadata.get("icon_emoji"));
        assertEquals("#random", metadata.get("channel"));
    }

    @Test
    void getMetadata_withOnlyRequiredFields_shouldNotIncludeNulls() {
        // Given
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .build();

        // When
        Map<String, Object> metadata = notification.getMetadata();

        // Then
        assertFalse(metadata.containsKey("username"));
        assertFalse(metadata.containsKey("icon_emoji"));
        assertFalse(metadata.containsKey("channel"));
    }

    @Test
    void getMetadataAsString_shouldWorkWithWebhookUrl() {
        // Given
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://example.com")
                .build();

        // When
        String webhookUrl = notification.getMetadataAsString("webhook_url");

        // Then
        assertEquals("https://example.com", webhookUrl);
    }

    @Test
    void toString_shouldMaskWebhookUrl() {
        // Given
        SlackNotification notification = SlackNotification.builder()
                .message("Test message for security")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .username("TestBot")
                .build();

        // When
        String result = notification.toString();

        // Then
        assertTrue(result.contains("***")); // Webhook should be masked
        assertFalse(result.contains("https://hooks.slack.com/services/T00/B00/XXX")); // Full URL not exposed
        assertTrue(result.contains("TestBot")); // Other fields visible
    }

    @Test
    void toString_withLongMessage_shouldTruncate() {
        // Given
        String longMessage = "This is a very long message that will be truncated in the toString output";
        SlackNotification notification = SlackNotification.builder()
                .message(longMessage)
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .build();

        // When
        String result = notification.toString();

        // Then
        assertTrue(result.contains("..."));
    }

    @Test
    void builder_allowsMethodChaining() {
        // This is more of a compilation test - ensuring fluent API works
        SlackNotification notification = SlackNotification.builder()
                .message("Test")
                .webhookUrl("https://example.com")
                .username("Bot")
                .iconEmoji(":robot:")
                .channel("#test")
                .build();

        assertNotNull(notification);
    }
}