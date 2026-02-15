package org.example.core.notification.response;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for NotificationResponseImpl.
 * Tests builder, factory methods, and convenience methods.
 */
class NotificationResponseImplTest {

    @Test
    void success_shouldCreateSuccessResponse() {
        // When
        NotificationResponse response = NotificationResponseImpl.success("slack", "msg-123");

        // Then
        assertEquals("slack", response.getProvider());
        assertEquals(NotificationResponse.Status.SUCCESS, response.getStatus());
        assertEquals("msg-123", response.getMessageId());
        assertNull(response.getErrorMessage());
        assertTrue(response.isSuccess());
        assertFalse(response.isFailure());
    }

    @Test
    void failure_shouldCreateFailureResponse() {
        // When
        NotificationResponse response = NotificationResponseImpl.failure("email", "SMTP error");

        // Then
        assertEquals("email", response.getProvider());
        assertEquals(NotificationResponse.Status.FAILED, response.getStatus());
        assertNull(response.getMessageId());
        assertEquals("SMTP error", response.getErrorMessage());
        assertFalse(response.isSuccess());
        assertTrue(response.isFailure());
    }

    @Test
    void builder_withAllFields_shouldCreateResponse() {
        // Given
        Instant timestamp = Instant.now();

        // When
        NotificationResponse response = NotificationResponseImpl.builder()
                .provider("sms")
                .status(NotificationResponse.Status.SUCCESS)
                .messageId("sms-456")
                .timestamp(timestamp)
                .build();

        // Then
        assertEquals("sms", response.getProvider());
        assertEquals(NotificationResponse.Status.SUCCESS, response.getStatus());
        assertEquals("sms-456", response.getMessageId());
        assertEquals(timestamp, response.getTimestamp());
    }

    @Test
    void builder_withoutProvider_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                NotificationResponseImpl.builder()
                        .status(NotificationResponse.Status.SUCCESS)
                        .build()
        );
    }

    @Test
    void builder_withoutStatus_shouldThrowException() {
        // When & Then
        assertThrows(NullPointerException.class, () ->
                NotificationResponseImpl.builder()
                        .provider("slack")
                        .build()
        );
    }

    @Test
    void builder_withoutTimestamp_shouldUseCurrentTime() {
        // Given
        Instant before = Instant.now();

        // When
        NotificationResponse response = NotificationResponseImpl.builder()
                .provider("slack")
                .status(NotificationResponse.Status.SUCCESS)
                .build();

        // Then
        Instant after = Instant.now();
        assertNotNull(response.getTimestamp());
        assertTrue(response.getTimestamp().isAfter(before.minusSeconds(1)));
        assertTrue(response.getTimestamp().isBefore(after.plusSeconds(1)));
    }

    @Test
    void getError_withErrorMessage_shouldReturnOptionalWithValue() {
        // Given
        NotificationResponse response = NotificationResponseImpl.failure("email", "Connection timeout");

        // When & Then
        assertTrue(response.getError().isPresent());
        assertEquals("Connection timeout", response.getError().get());
    }

    @Test
    void getError_withoutErrorMessage_shouldReturnEmptyOptional() {
        // Given
        NotificationResponse response = NotificationResponseImpl.success("slack", "msg-123");

        // When & Then
        assertTrue(response.getError().isEmpty());
    }

    @Test
    void toString_withSuccess_shouldShowSuccessStatus() {
        // Given
        NotificationResponse response = NotificationResponseImpl.success("slack", "msg-123");

        // When
        String result = response.toString();

        // Then
        assertTrue(result.contains("slack"));
        assertTrue(result.contains("Success"));
    }

    @Test
    void toString_withFailure_shouldShowFailedStatus() {
        // Given
        NotificationResponse response = NotificationResponseImpl.failure("email", "Error");

        // When
        String result = response.toString();

        // Then
        assertTrue(result.contains("email"));
        assertTrue(result.contains("Failed"));
    }

    @Test
    void isSuccess_withSuccessStatus_shouldReturnTrue() {
        // Given
        NotificationResponse response = NotificationResponseImpl.builder()
                .provider("slack")
                .status(NotificationResponse.Status.SUCCESS)
                .build();

        // Then
        assertTrue(response.isSuccess());
    }

    @Test
    void isFailure_withFailedStatus_shouldReturnTrue() {
        // Given
        NotificationResponse response = NotificationResponseImpl.builder()
                .provider("slack")
                .status(NotificationResponse.Status.FAILED)
                .build();

        // Then
        assertTrue(response.isFailure());
    }

    @Test
    void builder_canSetErrorMessageOnSuccess() {
        // This is allowed but semantically weird - testing flexibility
        NotificationResponse response = NotificationResponseImpl.builder()
                .provider("slack")
                .status(NotificationResponse.Status.SUCCESS)
                .messageId("msg-123")
                .errorMessage("Not really an error")
                .build();

        // Then
        assertTrue(response.isSuccess());
        assertEquals("Not really an error", response.getErrorMessage());
    }
}