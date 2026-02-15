package org.example.providers.email;

import org.example.core.notification.Notification;
import org.example.core.notification.NotificationImpl;
import org.example.core.notification.response.NotificationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EmailProvider.
 * Uses a mock SMTP client to test provider logic without making real SMTP connections.
 */
class EmailProviderTest {

    private MockEmailSmtpClient mockSmtpClient;
    private EmailProvider provider;

    @BeforeEach
    void setUp() {
        mockSmtpClient = new MockEmailSmtpClient();
        provider = new EmailProvider(mockSmtpClient);
    }

    @Test
    void getName_shouldReturnEmail() {
        // Then
        assertEquals("email", provider.getName());
    }

    @Test
    void send_withValidNotification_shouldSucceed() {
        // Given
        mockSmtpClient.setNextResponse(new EmailSmtpClient.SmtpResponse(250, "OK"));

        Notification notification = NotificationImpl.builder()
                .message("Test email body")
                .addMetadata("to", "user@example.com")
                .addMetadata("from", "noreply@example.com")
                .addMetadata("subject", "Test Subject")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertTrue(response.isSuccess());
        assertEquals("email", response.getProvider());
        assertNotNull(response.getMessageId());
        assertTrue(response.getMessageId().startsWith("email-"));
    }

    @Test
    void send_withEmailNotification_shouldSucceed() {
        // Given
        mockSmtpClient.setNextResponse(new EmailSmtpClient.SmtpResponse(250, "OK"));

        EmailNotification notification = EmailNotification.builder()
                .message("Type-safe email")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertTrue(response.isSuccess());
    }

    @Test
    void send_withoutTo_shouldFail() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("from", "noreply@example.com")
                .addMetadata("subject", "Test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("to"));
    }

    @Test
    void send_withoutFrom_shouldFail() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("to", "user@example.com")
                .addMetadata("subject", "Test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("from"));
    }

    @Test
    void send_withoutSubject_shouldFail() {
        // Given
        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("to", "user@example.com")
                .addMetadata("from", "noreply@example.com")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertTrue(response.getErrorMessage().contains("subject"));
    }

    @Test
    void send_withSmtpError_shouldFail() {
        // Given
        mockSmtpClient.setNextResponse(new EmailSmtpClient.SmtpResponse(550, "Mailbox unavailable"));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("to", "user@example.com")
                .addMetadata("from", "noreply@example.com")
                .addMetadata("subject", "Test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorMessage());
        assertTrue(response.getErrorMessage().contains("550"));
    }

    @Test
    void send_withException_shouldReturnFailureResponse() {
        // Given
        mockSmtpClient.setShouldThrowException(true);

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("to", "user@example.com")
                .addMetadata("from", "noreply@example.com")
                .addMetadata("subject", "Test")
                .build();

        // When
        NotificationResponse response = provider.send(notification);

        // Then
        assertFalse(response.isSuccess());
        assertNotNull(response.getErrorMessage());
    }

    @Test
    void send_withCcAndBcc_shouldIncludeThem() {
        // Given
        mockSmtpClient.setNextResponse(new EmailSmtpClient.SmtpResponse(250, "OK"));

        Notification notification = NotificationImpl.builder()
                .message("Test")
                .addMetadata("to", "user@example.com")
                .addMetadata("from", "sender@example.com")
                .addMetadata("subject", "Test")
                .addMetadata("cc", Arrays.asList("cc1@example.com", "cc2@example.com"))
                .addMetadata("bcc", Arrays.asList("bcc@example.com"))
                .build();

        // When
        provider.send(notification);

        // Then
        EmailSmtpClient.EmailMessage sentMessage = mockSmtpClient.getLastMessage();
        assertNotNull(sentMessage);
        assertEquals(2, sentMessage.getCc().size());
        assertEquals(1, sentMessage.getBcc().size());
    }

    @Test
    void send_shouldBuildCorrectEmailMessage() {
        // Given
        mockSmtpClient.setNextResponse(new EmailSmtpClient.SmtpResponse(250, "OK"));

        Notification notification = NotificationImpl.builder()
                .message("Email body content")
                .addMetadata("to", "recipient@example.com")
                .addMetadata("from", "sender@example.com")
                .addMetadata("subject", "Important Message")
                .build();

        // When
        provider.send(notification);

        // Then
        EmailSmtpClient.EmailMessage message = mockSmtpClient.getLastMessage();
        assertNotNull(message);
        assertEquals("recipient@example.com", message.getTo());
        assertEquals("sender@example.com", message.getFrom());
        assertEquals("Important Message", message.getSubject());
        assertEquals("Email body content", message.getBody());
    }

    /**
     * Mock implementation of EmailSmtpClient for testing.
     */
    static class MockEmailSmtpClient extends EmailSmtpClient {
        private SmtpResponse nextResponse;
        private boolean shouldThrowException = false;
        private EmailMessage lastMessage;

        public void setNextResponse(SmtpResponse response) {
            this.nextResponse = response;
        }

        public void setShouldThrowException(boolean shouldThrow) {
            this.shouldThrowException = shouldThrow;
        }

        public EmailMessage getLastMessage() {
            return lastMessage;
        }

        @Override
        public SmtpResponse send(EmailMessage email) {
            this.lastMessage = email;

            if (shouldThrowException) {
                throw new RuntimeException("Simulated SMTP exception");
            }

            return nextResponse != null ? nextResponse : new SmtpResponse(250, "OK");
        }
    }
}