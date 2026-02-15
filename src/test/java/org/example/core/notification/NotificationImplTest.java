package org.example.core.notification;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NotificationImpl.
 * Tests builder pattern, validation, and factory methods.
 */
class NotificationImplTest {

    @Test
    void builder_withValidData_shouldCreateNotification() {
        // Given
        String message = "Test message";
        Map<String, Object> metadata = Map.of("key", "value");

        // When
        Notification notification = NotificationImpl.builder()
                .message(message)
                .metadata(metadata)
                .build();

        // Then
        assertNotNull(notification);
        assertEquals(message, notification.getMessage());
        assertEquals("value", notification.getMetadata().get("key"));
    }

    @Test
    void builder_withNullMessage_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                NotificationImpl.builder()
                        .message(null)
                        .build()
        );
    }

    @Test
    void builder_withEmptyMessage_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                NotificationImpl.builder()
                        .message("")
                        .build()
        );
    }

    @Test
    void builder_withBlankMessage_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                NotificationImpl.builder()
                        .message("   ")
                        .build()
        );
    }

    @Test
    void builder_addMetadata_shouldAddSingleEntry() {
        // When
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("key1", "value1")
                .addMetadata("key2", 123)
                .build();

        // Then
        assertEquals("value1", notification.getMetadata().get("key1"));
        assertEquals(123, notification.getMetadata().get("key2"));
    }

    @Test
    void getMetadata_shouldReturnDefensiveCopy() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("key", "value")
                .build();

        // When - try to modify returned metadata
        Map<String, Object> metadata = notification.getMetadata();
        metadata.put("hack", "attempt");

        // Then - original should be unchanged
        assertNull(notification.getMetadata().get("hack"));
    }

    @Test
    void getMetadataAsString_withExistingKey_shouldReturnValue() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("url", "https://example.com")
                .build();

        // When
        String url = notification.getMetadataAsString("url");

        // Then
        assertEquals("https://example.com", url);
    }

    @Test
    void getMetadataAsString_withNonExistingKey_shouldReturnNull() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .build();

        // When
        String value = notification.getMetadataAsString("nonexistent");

        // Then
        assertNull(value);
    }

    @Test
    void getMetadataAsString_withNonStringValue_shouldConvertToString() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("number", 42)
                .build();

        // When
        String value = notification.getMetadataAsString("number");

        // Then
        assertEquals("42", value);
    }

    @Test
    void from_withValidParams_shouldCreateNotification() {
        // Given
        Map<String, Object> params = new HashMap<>();
        params.put("message", "Hello");
        params.put("key1", "value1");
        params.put("key2", "value2");

        // When
        NotificationImpl notification = NotificationImpl.from(params);

        // Then
        assertEquals("Hello", notification.getMessage());
        assertEquals("value1", notification.getMetadataAsString("key1"));
        assertEquals("value2", notification.getMetadataAsString("key2"));
        assertNull(notification.getMetadata().get("message")); // message should not be in metadata
    }

    @Test
    void from_withNullParams_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                NotificationImpl.from(null)
        );
    }

    @Test
    void from_withoutMessage_shouldThrowException() {
        // Given
        Map<String, Object> params = Map.of("key", "value");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                NotificationImpl.from(params)
        );
    }

    @Test
    void from_withBlankMessage_shouldThrowException() {
        // Given
        Map<String, Object> params = Map.of("message", "   ");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                NotificationImpl.from(params)
        );
    }

    @Test
    void toString_shouldIncludeMessagePreview() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Short message")
                .build();

        // When
        String result = notification.toString();

        // Then
        assertTrue(result.contains("Short message"));
    }

    @Test
    void toString_withLongMessage_shouldTruncate() {
        // Given
        String longMessage = "This is a very long message that should be truncated in the toString output";
        Notification notification = NotificationImpl.builder()
                .message(longMessage)
                .build();

        // When
        String result = notification.toString();

        // Then
        assertTrue(result.contains("..."));
        assertTrue(result.length() < longMessage.length() + 50);
    }
}