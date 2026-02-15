package org.example.providers.email;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EmailNotification.
 * Tests type-safe builder, validation, and metadata conversion.
 */
class EmailNotificationTest {

    @Test
    void builder_withRequiredFields_shouldCreateNotification() {
        // When
        EmailNotification notification = EmailNotification.builder()
                .message("Test message")
                .to("user@example.com")
                .from("noreply@example.com")
                .subject("Test Subject")
                .build();

        // Then
        assertNotNull(notification);
        assertEquals("Test message", notification.getMessage());
        assertEquals("user@example.com", notification.getTo());
        assertEquals("noreply@example.com", notification.getFrom());
        assertEquals("Test Subject", notification.getSubject());
    }

    @Test
    void builder_withAllFields_shouldCreateNotification() {
        // When
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Subject")
                .addCc("cc1@example.com")
                .addCc("cc2@example.com")
                .addBcc("bcc@example.com")
                .build();

        // Then
        assertEquals("Test", notification.getMessage());
        assertEquals(2, notification.getCc().size());
        assertTrue(notification.getCc().contains("cc1@example.com"));
        assertEquals(1, notification.getBcc().size());
    }

    @Test
    void builder_withoutMessage_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                EmailNotification.builder()
                        .to("user@example.com")
                        .from("noreply@example.com")
                        .subject("Subject")
                        .build()
        );
    }

    @Test
    void builder_withoutTo_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .from("noreply@example.com")
                        .subject("Subject")
                        .build()
        );
    }

    @Test
    void builder_withoutFrom_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .to("user@example.com")
                        .subject("Subject")
                        .build()
        );
    }

    @Test
    void builder_withoutSubject_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .to("user@example.com")
                        .from("noreply@example.com")
                        .build()
        );
    }

    @Test
    void builder_withInvalidToEmail_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .to("invalid-email")
                        .from("noreply@example.com")
                        .subject("Subject")
                        .build()
        );
    }

    @Test
    void builder_withInvalidFromEmail_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .to("user@example.com")
                        .from("invalid-email")
                        .subject("Subject")
                        .build()
        );
    }

    @Test
    void builder_withBlankSubject_shouldThrowException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                EmailNotification.builder()
                        .message("Test")
                        .to("user@example.com")
                        .from("noreply@example.com")
                        .subject("   ")
                        .build()
        );
    }

    @Test
    void getMetadata_shouldIncludeAllFields() {
        // Given
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Hello")
                .addCc("cc@example.com")
                .build();

        // When
        Map<String, Object> metadata = notification.getMetadata();

        // Then
        assertEquals("user@example.com", metadata.get("to"));
        assertEquals("sender@example.com", metadata.get("from"));
        assertEquals("Hello", metadata.get("subject"));
        assertNotNull(metadata.get("cc"));
    }

    @Test
    void getMetadata_withoutOptionalFields_shouldNotIncludeNulls() {
        // Given
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Hello")
                .build();

        // When
        Map<String, Object> metadata = notification.getMetadata();

        // Then
        assertFalse(metadata.containsKey("cc"));
        assertFalse(metadata.containsKey("bcc"));
    }

    @Test
    void getCc_shouldReturnDefensiveCopy() {
        // Given
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Hello")
                .addCc("cc@example.com")
                .build();

        // When - try to modify returned list
        notification.getCc().add("hacker@example.com");

        // Then - original should be unchanged
        assertEquals(1, notification.getCc().size());
    }

    @Test
    void cc_withList_shouldSetAllCc() {
        // When
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Hello")
                .cc(Arrays.asList("cc1@example.com", "cc2@example.com"))
                .build();

        // Then
        assertEquals(2, notification.getCc().size());
    }

    @Test
    void toString_shouldIncludeBasicInfo() {
        // Given
        EmailNotification notification = EmailNotification.builder()
                .message("Test message")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Test Subject")
                .build();

        // When
        String result = notification.toString();

        // Then
        assertTrue(result.contains("user@example.com"));
        assertTrue(result.contains("sender@example.com"));
        assertTrue(result.contains("Test Subject"));
    }

    @Test
    void builder_allowsMethodChaining() {
        // This is more of a compilation test
        EmailNotification notification = EmailNotification.builder()
                .message("Test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Hello")
                .addCc("cc1@example.com")
                .addCc("cc2@example.com")
                .addBcc("bcc@example.com")
                .build();

        assertNotNull(notification);
    }
}