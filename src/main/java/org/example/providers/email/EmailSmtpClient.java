package org.example.providers.email;

/**
 * Simulated SMTP client for email sending.
 *
 * In a real implementation, this would use JavaMail API or similar
 * to connect to an SMTP server and send emails.
 *
 * For the MVP, we simulate the SMTP interaction with console output.
 *
 * Design Decision: Each provider has its own client layer.
 * This keeps provider-specific logic isolated.
 */
public class EmailSmtpClient {

    /**
     * Simulates sending an email via SMTP.
     *
     * Real implementation would:
     * - Connect to SMTP server (smtp.gmail.com, smtp.sendgrid.net, etc.)
     * - Authenticate with credentials
     * - Send email with proper headers and body
     * - Handle responses and errors
     *
     * @param email the email to send
     * @return simulated response
     */
    public SmtpResponse send(EmailMessage email) {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║            SIMULATED SMTP SEND                         ║");
        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("  📧 From:    " + email.getFrom());
        System.out.println("  📬 To:      " + email.getTo());
        if (email.getCc() != null && !email.getCc().isEmpty()) {
            System.out.println("  📋 CC:      " + String.join(", ", email.getCc()));
        }
        if (email.getBcc() != null && !email.getBcc().isEmpty()) {
            System.out.println("  📋 BCC:     " + String.join(", ", email.getBcc()));
        }
        System.out.println("  📝 Subject: " + email.getSubject());
        System.out.println("  📄 Body:    " + truncate(email.getBody(), 60));
        System.out.println("  ✅ Status:  250 OK - Message accepted");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println();

        // Simulate successful SMTP response
        return new SmtpResponse(250, "Message accepted for delivery");
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Simple email message object for SMTP client
     */
    public static class EmailMessage {
        private final String from;
        private final String to;
        private final String subject;
        private final String body;
        private final java.util.List<String> cc;
        private final java.util.List<String> bcc;

        public EmailMessage(String from, String to, String subject, String body,
                            java.util.List<String> cc, java.util.List<String> bcc) {
            this.from = from;
            this.to = to;
            this.subject = subject;
            this.body = body;
            this.cc = cc;
            this.bcc = bcc;
        }

        public String getFrom() { return from; }
        public String getTo() { return to; }
        public String getSubject() { return subject; }
        public String getBody() { return body; }
        public java.util.List<String> getCc() { return cc; }
        public java.util.List<String> getBcc() { return bcc; }
    }

    /**
     * Simple response object from SMTP server
     */
    public static class SmtpResponse {
        private final int statusCode;
        private final String message;

        public SmtpResponse(int statusCode, String message) {
            this.statusCode = statusCode;
            this.message = message;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getMessage() {
            return message;
        }

        public boolean isSuccess() {
            // SMTP 2xx codes indicate success
            return statusCode >= 200 && statusCode < 300;
        }
    }
}