package org.example.providers.email;

import org.example.core.notification.Notification;
import org.example.core.notification.provider.NotificationProvider;
import org.example.core.notification.response.NotificationResponse;
import org.example.core.notification.response.NotificationResponseImpl;

import java.util.List;
import java.util.UUID;

/**
 * Email notification provider using SMTP.
 * This provider sends emails via SMTP protocol.
 * Supports standard email features: to, from, subject, cc, bcc.
 * Type-safe variant: Accepts EmailNotification for compile-time safety
 * Generic variant: Also accepts any Notification with metadata
 * Required metadata:
 * - to: Recipient email address
 * - from: Sender email address
 * - subject: Email subject
 * Optional metadata:
 * - cc: List of CC recipients
 * - bcc: List of BCC recipients
 */
public class EmailProvider implements NotificationProvider<Notification> {

    private static final String PROVIDER_NAME = "email";
    private final EmailSmtpClient smtpClient;

    public EmailProvider() {
        this.smtpClient = new EmailSmtpClient();
    }

    // Constructor for dependency injection (testing)
    public EmailProvider(EmailSmtpClient smtpClient) {
        this.smtpClient = smtpClient;
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public NotificationResponse send(Notification notification) {
        try {
            // 1. Validate required fields
            String to = notification.getMetadataAsString("to");
            if (to == null || to.isBlank()) {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "Missing required field: 'to'");
            }

            String from = notification.getMetadataAsString("from");
            if (from == null || from.isBlank()) {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "Missing required field: 'from'");
            }

            String subject = notification.getMetadataAsString("subject");
            if (subject == null || subject.isBlank()) {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "Missing required field: 'subject'");
            }

            // 2. Build email message
            EmailSmtpClient.EmailMessage emailMessage = buildEmailMessage(notification);

            // 3. Send via SMTP
            EmailSmtpClient.SmtpResponse response = smtpClient.send(emailMessage);

            // 4. Handle response
            if (response.isSuccess()) {
                String messageId = generateMessageId();
                return NotificationResponseImpl.success(PROVIDER_NAME, messageId);
            } else {
                return NotificationResponseImpl.failure(PROVIDER_NAME,
                        "SMTP error: " + response.getStatusCode() + " - " + response.getMessage());
            }

        } catch (Exception e) {
            return NotificationResponseImpl.failure(PROVIDER_NAME,
                    "Error sending email: " + e.getMessage());
        }
    }

    /**
     * Type-safe send method for EmailNotification.
     * Provides compile-time safety for email-specific fields.
     */
    public NotificationResponse send(EmailNotification notification) {
        // Delegate to generic send method
        return send((Notification) notification);
    }

    /**
     * Builds SMTP email message from generic notification
     */
    private EmailSmtpClient.EmailMessage buildEmailMessage(Notification notification) {
        String to = notification.getMetadataAsString("to");
        String from = notification.getMetadataAsString("from");
        String subject = notification.getMetadataAsString("subject");
        String body = notification.getMessage();

        // Extract CC and BCC if present
        List<String> cc = extractEmailList(notification, "cc");
        List<String> bcc = extractEmailList(notification, "bcc");

        return new EmailSmtpClient.EmailMessage(from, to, subject, body, cc, bcc);
    }

    /**
     * Extracts email list from metadata
     */
    @SuppressWarnings("unchecked")
    private List<String> extractEmailList(Notification notification, String key) {
        Object value = notification.getMetadata().get(key);
        if (value instanceof List) {
            return (List<String>) value;
        }
        return null;
    }

    /**
     * Generates a simulated message ID.
     * In a real implementation, the SMTP server would provide this.
     */
    private String generateMessageId() {
        return "email-" + UUID.randomUUID().toString().substring(0, 8);
    }
}