package org.example.providers.email;

import org.example.core.notification.Notification;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Type-safe notification implementation for Email.
 * Provides compile-time safety for email-specific fields like to, from, subject, etc.
 * Example:
 * <pre>
 * EmailNotification email = EmailNotification.builder()
 *     .to("user@example.com")
 *     .from("noreply@example.com")
 *     .subject("Welcome!")
 *     .message("Welcome to our service")
 *     .build();
 * </pre>
 */
public class EmailNotification implements Notification {

    private final String message;
    private final String to;
    private final String from;
    private final String subject;
    private final List<String> cc;
    private final List<String> bcc;

    private EmailNotification(Builder builder) {
        this.message = builder.message;
        this.to = builder.to;
        this.from = builder.from;
        this.subject = builder.subject;
        this.cc = builder.cc != null ? new ArrayList<>(builder.cc) : null;
        this.bcc = builder.bcc != null ? new ArrayList<>(builder.bcc) : null;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public Map<String, Object> getMetadata() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("to", to);
        metadata.put("from", from);
        metadata.put("subject", subject);
        if (cc != null && !cc.isEmpty()) metadata.put("cc", cc);
        if (bcc != null && !bcc.isEmpty()) metadata.put("bcc", bcc);
        return metadata;
    }

    // Type-safe getters
    public String getTo() {
        return to;
    }

    public String getFrom() {
        return from;
    }

    public String getSubject() {
        return subject;
    }

    public List<String> getCc() {
        return cc != null ? new ArrayList<>(cc) : new ArrayList<>();
    }

    public List<String> getBcc() {
        return bcc != null ? new ArrayList<>(bcc) : new ArrayList<>();
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder for EmailNotification
     */
    public static class Builder {
        private String message;
        private String to;
        private String from;
        private String subject;
        private List<String> cc;
        private List<String> bcc;

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder to(String to) {
            this.to = to;
            return this;
        }

        public Builder from(String from) {
            this.from = from;
            return this;
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder cc(List<String> cc) {
            this.cc = cc;
            return this;
        }

        public Builder addCc(String email) {
            if (this.cc == null) {
                this.cc = new ArrayList<>();
            }
            this.cc.add(email);
            return this;
        }

        public Builder bcc(List<String> bcc) {
            this.bcc = bcc;
            return this;
        }

        public Builder addBcc(String email) {
            if (this.bcc == null) {
                this.bcc = new ArrayList<>();
            }
            this.bcc.add(email);
            return this;
        }

        public EmailNotification build() {
            // Validation
            Objects.requireNonNull(message, "Message cannot be null");
            if (message.isBlank()) {
                throw new IllegalArgumentException("Message cannot be empty");
            }

            Objects.requireNonNull(to, "To address cannot be null");
            if (to.isBlank()) {
                throw new IllegalArgumentException("To address cannot be empty");
            }

            Objects.requireNonNull(from, "From address cannot be null");
            if (from.isBlank()) {
                throw new IllegalArgumentException("From address cannot be empty");
            }

            Objects.requireNonNull(subject, "Subject cannot be null");
            if (subject.isBlank()) {
                throw new IllegalArgumentException("Subject cannot be empty");
            }

            // Basic email validation
            if (!isValidEmail(to)) {
                throw new IllegalArgumentException("Invalid 'to' email address: " + to);
            }
            if (!isValidEmail(from)) {
                throw new IllegalArgumentException("Invalid 'from' email address: " + from);
            }

            return new EmailNotification(this);
        }

        private boolean isValidEmail(String email) {
            // Simple email validation
            return email != null && email.contains("@") && email.contains(".");
        }
    }

    @Override
    public String toString() {
        return String.format("EmailNotification{to='%s', from='%s', subject='%s', message='%s'}",
                to,
                from,
                subject,
                message.length() > 30 ? message.substring(0, 27) + "..." : message);
    }
}