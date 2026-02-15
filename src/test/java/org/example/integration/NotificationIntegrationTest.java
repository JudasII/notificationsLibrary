package org.example.integration;

import org.example.core.Notifier;
import org.example.core.notification.NotificationImpl;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.providers.email.EmailNotification;
import org.example.providers.slack.SlackNotification;
import org.example.providers.slack.SlackProvider;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the notification system.
 * Tests end-to-end flows with simulated clients.
 */
class NotificationIntegrationTest {

    @Test
    void endToEnd_slackGenericNotification_shouldWork() {
        Map<String, Object> params = Map.of(
                "message", "Integration test message",
                "webhook_url", "https://hooks.slack.com/services/T00/B00/XXX"
        );

        NotificationResponse response = Notifier.notify("slack", params);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("slack", response.getProvider());
        assertNotNull(response.getMessageId());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void endToEnd_slackTypeSafeNotification_shouldWork() {
        SlackNotification notification = SlackNotification.builder()
                .message("Type-safe integration test")
                .webhookUrl("https://hooks.slack.com/services/T00/B00/XXX")
                .username("TestBot")
                .iconEmoji(":robot_face:")
                .channel("#testing")
                .build();

        NotificationProvider<?> provider = Notifier.get("slack");

        NotificationResponse response = ((SlackProvider) provider).send(notification);

        assertTrue(response.isSuccess());
        assertEquals("slack", response.getProvider());
    }

    @Test
    void endToEnd_emailGenericNotification_shouldWork() {
        Map<String, Object> params = Map.of(
                "message", "Test email body",
                "to", "user@example.com",
                "from", "noreply@example.com",
                "subject", "Test Subject"
        );

        NotificationResponse response = Notifier.notify("email", params);

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("email", response.getProvider());
        assertNotNull(response.getMessageId());
    }

    @Test
    void endToEnd_emailTypeSafeNotification_shouldWork() {
        EmailNotification notification = EmailNotification.builder()
                .message("Type-safe email test")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Test")
                .addCc("cc@example.com")
                .build();

        NotificationProvider<?> provider = Notifier.get("email");

        @SuppressWarnings("unchecked")
        NotificationResponse response = ((NotificationProvider<org.example.core.notification.Notification>) provider)
                .send(notification);

        assertTrue(response.isSuccess());
        assertEquals("email", response.getProvider());
    }

    @Test
    void endToEnd_missingRequiredField_shouldReturnFailure() {
        Map<String, Object> params = Map.of("message", "Test");

        NotificationResponse response = Notifier.notify("slack", params);

        assertFalse(response.isSuccess());
        assertTrue(response.isFailure());
        assertNotNull(response.getErrorMessage());
        assertTrue(response.getErrorMessage().toLowerCase().contains("webhook"));
    }

    @Test
    void endToEnd_invalidProvider_shouldThrowException() {
        Map<String, Object> params = Map.of("message", "Test");

        assertThrows(IllegalArgumentException.class, () ->
                Notifier.notify("nonexistent", params)
        );
    }

    @Test
    void endToEnd_builderPattern_shouldWork() {
        var notification = NotificationImpl.builder()
                .message("Builder pattern test")
                .addMetadata("webhook_url", "https://hooks.slack.com/test")
                .addMetadata("username", "BuilderBot")
                .build();

        NotificationProvider<?> provider = Notifier.get("slack");

        @SuppressWarnings("unchecked")
        NotificationResponse response = ((NotificationProvider<org.example.core.notification.Notification>) provider)
                .send(notification);

        assertTrue(response.isSuccess());
    }

    @Test
    void endToEnd_multipleNotifications_shouldAllSucceed() {
        String[] messages = {
                "First message",
                "Second message",
                "Third message"
        };

        for (String message : messages) {
            NotificationResponse response = Notifier.notify("slack", Map.of(
                    "message", message,
                    "webhook_url", "https://hooks.slack.com/test"
            ));

            assertTrue(response.isSuccess(), "Failed for message: " + message);
            assertNotNull(response.getMessageId());
        }
    }

    @Test
    void endToEnd_providerLookup_isCaseInsensitive() {
        NotificationProvider<?> slack1 = Notifier.get("slack");
        NotificationProvider<?> slack2 = Notifier.get("SLACK");
        NotificationProvider<?> slack3 = Notifier.get("Slack");

        assertNotNull(slack1);
        assertNotNull(slack2);
        assertNotNull(slack3);
        assertEquals(slack1.getName(), slack2.getName());
        assertEquals(slack2.getName(), slack3.getName());
    }

    @Test
    void endToEnd_responseMetadata_shouldBeComplete() {
        NotificationResponse response = Notifier.notify("slack", Map.of(
                "message", "Metadata test",
                "webhook_url", "https://hooks.slack.com/test"
        ));

        assertNotNull(response.getProvider());
        assertNotNull(response.getStatus());
        assertNotNull(response.getTimestamp());

        if (response.isSuccess()) {
            assertNotNull(response.getMessageId());
            assertNull(response.getErrorMessage());
        } else {
            assertNull(response.getMessageId());
            assertNotNull(response.getErrorMessage());
        }
    }

    @Test
    void endToEnd_slackSpecificFields_shouldWork() {
        Map<String, Object> params = Map.of(
                "message", "Full featured message",
                "webhook_url", "https://hooks.slack.com/test",
                "username", "IntegrationBot",
                "icon_emoji", ":tada:",
                "channel", "#integration-tests"
        );

        NotificationResponse response = Notifier.notify("slack", params);

        assertTrue(response.isSuccess());
    }

    @Test
    void endToEnd_emailWithCc_shouldWork() {
        EmailNotification notification = EmailNotification.builder()
                .message("Email with CC")
                .to("user@example.com")
                .from("sender@example.com")
                .subject("Test CC")
                .addCc("cc1@example.com")
                .addCc("cc2@example.com")
                .build();

        NotificationProvider<?> provider = Notifier.get("email");

        @SuppressWarnings("unchecked")
        NotificationResponse response = ((NotificationProvider<org.example.core.notification.Notification>) provider)
                .send(notification);

        assertTrue(response.isSuccess());
    }

    @Test
    void endToEnd_allProvidersRegistered_shouldBeAvailable() {
        assertTrue(Notifier.hasProvider("slack"));
        assertTrue(Notifier.hasProvider("email"));

        // Telegram is optional - only registered if env var is set
        // Not testing it here as it depends on configuration
    }
}